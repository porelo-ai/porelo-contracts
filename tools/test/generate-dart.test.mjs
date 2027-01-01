// What the Dart generator refuses, so that a contract's form it does not know never reaches a client half read.
import assert from "node:assert/strict";
import { spawnSync } from "node:child_process";
import { existsSync, mkdtempSync, readFileSync, rmSync, writeFileSync } from "node:fs";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { test } from "node:test";
import { fileURLToPath } from "node:url";

const here = fileURLToPath(new URL(".", import.meta.url));

/** Runs the generator on the sample contract changed by `change`. */
function run(change) {
    const folder = mkdtempSync(join(tmpdir(), "generate-dart-"));
    try {
        const document = JSON.parse(readFileSync(join(here, "openapi", "sample.json"), "utf8"));
        change(document, document.components.schemas);
        writeFileSync(join(folder, "sample.json"), JSON.stringify(document));
        const { status, stderr } = spawnSync(
            process.execPath,
            [join(here, "..", "generate-dart.mjs"), join(folder, "lib"), join(folder, "sample.json")],
            { encoding: "utf8" },
        );
        const lib = join(folder, "lib");
        const text = (name) => (existsSync(join(lib, name)) ? readFileSync(join(lib, name), "utf8") : "");
        return { status, stderr, written: existsSync(lib), planner: text("planner.dart"), sample: text("sample.dart") };
    } finally {
        rmSync(folder, { recursive: true });
    }
}

test("the sample itself is generated", () => assert.equal(run(() => {}).status, 0));

test("a contract without calls has its documents and no client", () => {
    const { status, sample } = run((document) => {
        document.paths = {};
    });
    assert.equal(status, 0);
    assert.match(sample, /static const calls = <ContractCall>\[/);
    assert.match(sample, /factory \w+\.fromJson/);
    assert.doesNotMatch(sample, /class \w+Client/);
});

/** Makes the sample a planner whose one path takes `sent` and answers `answered`. */
const planner = (sent, answered) => (document) => {
    document["x-porelo-contract"].contract = "Planner";
    document.components.schemas = { Bytes: { type: "string", format: "binary" } };
    const bytes = { schema: { $ref: "#/components/schemas/Bytes" } };
    const item = { name: "item", in: "path", required: true, schema: { type: "string" } };
    document.paths = {
        "/items/{item}/files": {
            parameters: [item],
            post: {
                operationId: "sendFile",
                parameters: [{ name: "name", in: "query", required: true, schema: { type: "string" } }],
                requestBody: { required: true, content: { [sent]: bytes } },
                responses: { 204: { description: "Taken." } },
            },
            get: { operationId: "readFile", responses: { 200: { description: "The file.", content: { [answered]: bytes } } } },
        },
    };
};

test("a file is sent as its bytes and answered as it comes", () => {
    const { status, stderr, planner: text } = run(planner("application/octet-stream", "*/*"));
    assert.equal(status, 0, stderr);
    assert.match(text, /Future<void> sendFile\(String item, Uint8List file, \{required String name\}\)/);
    assert.match(text, /Future<WireResponse> readFile\(String item\)/);
});

const refused = {
    "a body of another media type": [planner("text/plain", "*/*"), /Planner\.sendFile: a body that is no JSON/],
    "a JSON body before an answer that is a file": [
        (document) => {
            planner("application/octet-stream", "*/*")(document);
            const body = { required: true, content: { "application/json": { schema: { type: "object" } } } };
            document.paths["/items/{item}/files"].get.requestBody = body;
        },
        /Planner\.readFile: a body before an answer that is a file/,
    ],
    "an answer of another media type": [planner("application/octet-stream", "text/plain"), /Planner\.readFile: an answer of text\/plain/],
    "a choice between a text and a number": [
        (_, schemas) => (schemas.Fault.properties.place = { anyOf: [{ type: "string" }, { type: "integer" }] }),
        /Fault\.place/,
    ],
    "a member of an unknown form": [
        (_, schemas) => (schemas.Fault.properties.place = { prefixItems: [] }),
        /Fault\.place/,
    ],
    "a default asked of a member that is a text": [
        (_, schemas) => (schemas.Fault.properties.place = { type: "string", default: "a", "x-porelo-absent": "default" }),
        /Fault\.place/,
    ],
    "a default asked of a member that has none": [
        (_, schemas) => (schemas.Fault.properties.place = { type: "boolean", "x-porelo-absent": "default" }),
        /Fault\.place/,
    ],
    "two members of one name in Dart": [
        (_, schemas) => (schemas.Every.properties.withHyphen = { type: "string" }),
        /Every\..*withHyphen/,
    ],
    "a call off its contract's path": [
        (document) => {
            document.paths["/Other/Read"] = document.paths["/Sample/Read"];
            delete document.paths["/Sample/Read"];
        },
        /Sample\.Read/,
    ],
    "an error without its one name": [
        (_, schemas) => schemas.Refused.properties.error.enum.push("Other"),
        /Refused/,
    ],
    "a word named as the list of the words is": [
        (_, schemas) => schemas.Fault.properties.level["x-porelo-words"].push("values"),
        /FaultLevel/,
    ],
    "a member functions beside one that names its function": [
        (_, schemas) => {
            schemas.Fault.properties.place["x-porelo-function"] = "core";
            schemas.Fault.properties.functions = { type: "string" };
        },
        /Fault: a member functions/,
    ],
    "a model that takes a name the code uses": [
        (_, schemas) => (schemas.Given = { type: "object", properties: { a: { type: "string" } } }),
        /Given/,
    ],
};

for (const [name, [change, place]] of Object.entries(refused)) {
    test(`${name} is refused by its place, and nothing is written`, () => {
        const { status, stderr, written } = run(change);
        assert.equal(status, 1);
        assert.match(stderr, place);
        assert.equal(written, false);
    });
}
