// What the Java generator refuses, and that names Java or the generated code uses themselves still give Java that compiles.
import assert from "node:assert/strict";
import { spawnSync } from "node:child_process";
import { existsSync, mkdirSync, readdirSync, writeFileSync } from "node:fs";
import { join } from "node:path";
import { test } from "node:test";
import { node, root, sample, withSample } from "./samples.mjs";

const prepared = (change) => withSample("sample", { sample: sample(change) }, (folder) =>
    node(join(folder, "tools/prepare-java.mjs"), join(folder, "openapi"), "sample", join(folder, "in")));

test("the sample itself is prepared", () => {
    const { status, stderr } = prepared(() => {});
    assert.equal(status, 0, stderr);
});

const refused = {
    "an error answered without a kind": [(_, schemas) => delete schemas.Refused["x-porelo-kind"], /Refused has no x-porelo-kind/],
    "an error without a kind that no call answers": [
        (_, schemas) => (schemas.Lost = { type: "object", properties: { error: { type: "string", enum: ["Lost"] }, parameters: { type: "object" } } }),
        /Lost has no x-porelo-kind/,
    ],
    "a model answered as a failure that is no error": [
        (document) => (document.paths["/Sample/Read"].post.responses[409] =
            { content: { "application/json": { schema: { $ref: "#/components/schemas/Fault" } } } }),
        /Fault has no x-porelo-kind/,
    ],
    "a call without an answer": [(document) => delete document.paths["/Sample/Nothing"].post.responses[200].content, /Sample\.Nothing/],
    "a kind that is none of the seven": [(_, schemas) => (schemas.Refused["x-porelo-kind"] = "forbidden"), /Refused.*forbidden/],
    "a member of an unknown form": [(_, schemas) => (schemas.Fault.properties.place = { prefixItems: [] }), /Fault\.place/],
    "a member of several types": [(_, schemas) => (schemas.Fault.properties.place = { type: ["string", "integer"] }), /Fault\.place/],
    "a choice between a text and a number": [
        (_, schemas) => (schemas.Fault.properties.place = { anyOf: [{ type: "string" }, { type: "integer" }] }),
        /Fault\.place/,
    ],
    "a map whose values may be null": [
        (_, schemas) => (schemas.Fault.properties.place = { type: "object", additionalProperties: { anyOf: [{ type: "string" }, { type: "null" }] } }),
        /Fault\.place/,
    ],
    "a model that takes over another's members": [
        (_, schemas) => (schemas.Fault.allOf = [{ $ref: "#/components/schemas/Refused" }]),
        /Fault/,
    ],
    "a misspelled word on how a call streams": [
        (document) => (document.paths["/Sample/Read"].post["x-porelo-stream"] = "Only"),
        /Sample\.Read.*Only/,
    ],
    "a misspelled word on what is left out": [
        (_, schemas) => (schemas.Fault.properties.place = { type: "string", "x-porelo-unreadable": "leaveout" }),
        /Fault\.place.*leaveout/,
    ],
    "a default asked of a member that is a text": [
        (_, schemas) => (schemas.Fault.properties.place = { type: "string", default: "a", "x-porelo-absent": "default" }),
        /Fault\.place/,
    ],
    "a default asked of a member that has none": [
        (_, schemas) => (schemas.Fault.properties.place = { type: "boolean", "x-porelo-absent": "default" }),
        /Fault\.place/,
    ],
    "an object without a name of its own": [
        (_, schemas) => (schemas.Fault.properties.place = { type: "object", properties: { a: { type: "string" } } }),
        /Fault\.place/,
    ],
    "two members of one name in Java": [
        (_, schemas) => Object.assign(schemas.Fault.properties, { class: { type: "string" }, class_: { type: "string" } }),
        /Fault\.class_/,
    ],
    "a model named as a file the generator makes": [
        (_, schemas) => (schemas.SampleErrors = { type: "object", properties: { a: { type: "string" } } }),
        /SampleErrors/,
    ],
};
for (const [name, [change, place]] of Object.entries(refused)) {
    test(`${name} is refused by its place`, () => {
        const { status, stderr } = prepared(change);
        assert.equal(status, 1, stderr);
        assert.match(stderr, place);
    });
}

test("reserved words and names the generated code uses give Java that compiles", () => {
    const generators = process.env.GENERATORS;
    assert.ok(generators, "GENERATORS names the folder of the generators, as generate.sh takes it");
    const jar = (start) => join(generators, readdirSync(generators).find((name) => name.startsWith(start)) ?? start);
    const names = ["List", "Members", "Map", "Set", "String", "Object", "Long", "Given", "Shape", "Reading", "Contract", "Function",
        "Call", "Limits", "Draft", "Builder", "Nullable", "Override", "Fault"];
    const change = (_, schemas) => {
        const text = { type: "string" };
        const properties = Object.fromEntries(["document", "document_", "value", "members_", "members", "each0", "each1", "class", "int", "this",
            "toString", "error", "status", "parameters", "typed", "read", "builder", "build", "SHAPE", "EMPTY"].map((name) => [name, text]));
        for (const name of names) {
            // Each refers to every other, so that a name is used where its own file and where another's stands.
            const others = Object.fromEntries(names.map((other) => [`of${other}`, { $ref: `#/components/schemas/${other}` }]));
            schemas[name] = { type: "object", "x-porelo-request": true, required: ["document", "members_", "class"], properties: {
                ...properties, ...others,
                list: { type: "array", items: { $ref: "#/components/schemas/List" } },
                map: { type: "object", additionalProperties: { $ref: "#/components/schemas/Map" } },
                given: { anyOf: [{ type: "array", items: { $ref: "#/components/schemas/Given" } }, { type: "null" }] },
            } };
        }
        schemas.Refused.properties.parameters = { type: "object", required: ["error", "class"], properties: {
            ...properties, models: { type: "array", items: { $ref: "#/components/schemas/List" } } } };
    };
    withSample("sample", { sample: sample(change) }, (folder) => {
        const templates = join(root, "templates/java");
        const run = (command, ...args) => {
            const { status, stdout, stderr, error } = spawnSync(command, args, { encoding: "utf8", cwd: folder });
            assert.equal(status, 0, `${command}: ${error ?? ""}${stdout}${stderr}`.slice(0, 5000));
        };
        run("cp", "-r", `${templates}/.`, join(folder, "templates/java"));
        run("bash", "tools/generate-java.sh", jar("openapi-generator-cli-"), jar("google-java-format-"), join(folder, "openapi"), "sample", join(folder, "java"));
        assert.ok(existsSync(join(folder, "java/org/fuin/sample/sample/List_.java")));
        // JSpecify's two annotations, so that the test needs no Maven repository.
        const annotations = join(folder, "stubs/org/jspecify/annotations");
        mkdirSync(annotations, { recursive: true });
        writeFileSync(join(annotations, "Nullable.java"), "package org.jspecify.annotations;\n@java.lang.annotation.Target(java.lang.annotation.ElementType.TYPE_USE)\npublic @interface Nullable {}\n");
        writeFileSync(join(annotations, "NullMarked.java"), "package org.jspecify.annotations;\npublic @interface NullMarked {}\n");
        const sources = readdirSync(join(folder, "java"), { recursive: true }).filter((name) => name.endsWith(".java")).map((name) => join(folder, "java", name));
        run("javac", "-proc:none", "-d", join(folder, "classes"), "-sourcepath",
            ["java", "stubs"].map((name) => join(folder, name)).concat(["base", "http"].map((name) => join(root, name, "src/main/java"))).join(":"), ...sources);
    });
});
