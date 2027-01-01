// What a contract's version must say: a change that breaks a caller or a server passes only with a new major, an
// addition only with a new minor, and no contract leaves the check.
import assert from "node:assert/strict";
import { spawnSync } from "node:child_process";
import { existsSync, mkdirSync, mkdtempSync, readFileSync, rmSync, writeFileSync } from "node:fs";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { test } from "node:test";
import { fileURLToPath } from "node:url";

const script = fileURLToPath(new URL("../check-versions.mjs", import.meta.url));
const ref = (name) => ({ $ref: `#/components/schemas/${name}` });
const json = (schema) => ({ content: { "application/json": { schema } } });
const text = () => ({ type: "string" });

/** A contract with a call, a stream, an error, a query and a model of each side; `Shared` is read and written. */
const sample = () => ({
    openapi: "3.1.0",
    info: { title: "Sample", version: "1.0", description: "Words." },
    paths: {
        "/Sample/Read": {
            post: {
                operationId: "Read",
                description: "Reads.",
                parameters: [{ $ref: "#/components/parameters/Page" }],
                requestBody: { required: true, ...json(ref("ReadRequest")) },
                responses: {
                    200: { description: "Done.", ...json(ref("ReadAnswer")) },
                    404: { description: "None.", ...json({ anyOf: [ref("NotThere"), ref("NoSuchCall")] }) },
                },
                "x-porelo-function": "read",
                "x-porelo-stream": "asked",
                "x-mcp": "true",
            },
        },
        "/Sample/Stop": {
            post: { operationId: "Stop", parameters: [], responses: { 200: { description: "Done." } } },
        },
    },
    components: {
        parameters: { Page: { name: "page", in: "query", required: false, schema: { type: "string", maxLength: 9 } } },
        schemas: {
            ReadRequest: {
                type: "object",
                required: ["name"],
                properties: {
                    name: { type: "string", maxLength: 10 },
                    note: text(),
                    clear: { anyOf: [text(), { type: "null" }] },
                    order: { type: "string", enum: ["up", "down"] },
                    hint: { type: "string", "x-porelo-words": ["a", "b"], "x-porelo-function": "read" },
                    shared: ref("Shared"),
                },
            },
            ReadAnswer: {
                type: "object",
                required: ["rows", "state"],
                properties: {
                    rows: { type: "array", items: ref("Row") },
                    state: { type: "string", enum: ["on", "off"] },
                    mark: { type: "string", "x-porelo-words": ["x", "y"] },
                    late: text(),
                    shared: ref("Shared"),
                },
            },
            Row: { type: "object", required: ["id"], properties: { id: { type: "integer" } } },
            Shared: { type: "object", required: ["kind"], properties: { kind: { type: "string", enum: ["p", "q"] }, more: text() } },
            ReadEvents: { type: "object", properties: { last: ref("Ended") } },
            Ended: { type: "object", required: ["why"], properties: { why: text() } },
            NotThere: {
                type: "object",
                required: ["error", "parameters"],
                properties: { error: { type: "string", enum: ["NotThere"] }, parameters: { type: "object", properties: { name: text() } } },
                "x-porelo-kind": "unknown",
            },
            NoSuchCall: {
                type: "object",
                required: ["error"],
                properties: { error: { type: "string", enum: ["NoSuchCall"] } },
                "x-porelo-kind": "unknown",
            },
        },
    },
    "x-porelo-contract": {
        service: "sample",
        contract: "Sample",
        functions: [
            { name: "read", mandatory: true, since: 0, calls: ["Read"] },
            { name: "stop", mandatory: false, since: 0, calls: ["Stop"] },
        ],
    },
});

/** Documents alone, as a command line's contract has them. */
const documents = () => {
    const document = sample();
    document.paths = {};
    delete document.components.parameters;
    return document;
};

/** A call that names its access and the right it needs. */
const marked = () => {
    const document = sample();
    Object.assign(document.paths["/Sample/Stop"].post, { "x-mcp-access": "read", "x-needs-right": "decide" });
    return document;
};

/** A call that says it is not for a task. */
const closed = () => {
    const document = sample();
    document.paths["/Sample/Stop"].post["x-porelo-task"] = "false the person's";
    return document;
};

/** Runs the check on a folder of its own that holds the contract `now` and the `baselines`, by contract and version. */
function run(now, baselines, options = []) {
    const root = mkdtempSync(join(tmpdir(), "check-versions-"));
    try {
        mkdirSync(join(root, "tools"));
        mkdirSync(join(root, "generated/openapi/3.1"), { recursive: true });
        writeFileSync(join(root, "tools/contracts.json"), JSON.stringify({ jar: { contracts: ["sample"] } }));
        writeFileSync(join(root, "generated/openapi/3.1/sample.json"), JSON.stringify(now));
        for (const [file, document] of Object.entries(baselines)) {
            mkdirSync(join(root, "baselines", file, ".."), { recursive: true });
            writeFileSync(join(root, "baselines", file), JSON.stringify(document));
        }
        const { status, stdout, stderr } = spawnSync(process.execPath, [script, ...options, root], { encoding: "utf8" });
        const file = (name) => {
            const path = join(root, "baselines", name);
            return existsSync(path) ? readFileSync(path, "utf8") : undefined;
        };
        return { status, lines: stderr.split("\n").filter(Boolean), stdout, written: file(`sample/${now.info.version}.json`) };
    } finally {
        rmSync(root, { recursive: true });
    }
}

const at = (document, version) => {
    document.info.version = version;
    return document;
};

test("a contract equal to its baseline passes", () => {
    const { status, lines } = run(sample(), { "sample/1.0.json": sample() });
    assert.deepEqual(lines, []);
    assert.equal(status, 0);
});

/** The sample with a member whose absence reads as its default. */
const filled = () => {
    const document = sample();
    document.components.schemas.ReadAnswer.properties.weak = { type: "boolean", default: true, "x-porelo-absent": "default" };
    return document;
};

/** Each change by what it is: how the sample changes, the place told, and the base it starts from when not `sample`. */
const schemas = (document) => document.components.schemas;
const members = (document, name) => schemas(document)[name].properties;
const breaking = {
    "a call removed": [(d) => delete d.paths["/Sample/Stop"], "/Sample/Stop"],
    "a call renamed": [(d) => (d.paths["/Sample/Read"].post.operationId = "Fetch"), "Read"],
    "a path changed": [
        (d) => {
            d.paths["/Sample/Halt"] = d.paths["/Sample/Stop"];
            delete d.paths["/Sample/Stop"];
        },
        "/Sample/Stop",
    ],
    "a method changed": [(d) => (d.paths["/Sample/Stop"] = { put: d.paths["/Sample/Stop"].post }), "/Sample/Stop"],
    "a member of a request removed": [(d) => delete members(d, "ReadRequest").note, "ReadRequest.note"],
    "two members that change places": [
        (d) => {
            const { late, ...others } = members(d, "ReadAnswer");
            schemas(d).ReadAnswer.properties = { late, ...others };
        },
        "ReadAnswer",
    ],
    "a member of an answer removed": [(d) => delete members(d, "ReadAnswer").late, "ReadAnswer.late"],
    "a member renamed": [
        (d) => {
            members(d, "Row").key = members(d, "Row").id;
            delete members(d, "Row").id;
            schemas(d).Row.required = ["key"];
        },
        "Row.id",
    ],
    "a member of a stream's event removed": [(d) => delete members(d, "Ended").why, "Ended.why"],
    "a member of an error's parameters removed": [
        (d) => delete members(d, "NotThere").parameters.properties.name,
        "NotThere.parameters.name",
    ],
    "a type removed": [
        (d) => {
            delete schemas(d).Row;
            members(d, "ReadAnswer").rows.items = { type: "object" };
        },
        "Row",
    ],
    "an error removed": [
        (d) => {
            delete schemas(d).NotThere;
            d.paths["/Sample/Read"].post.responses[404] = { description: "None.", ...json(ref("NoSuchCall")) };
        },
        "NotThere",
    ],
    "an error a call no longer answers": [
        (d) => d.paths["/Sample/Read"].post.responses[404].content["application/json"].schema.anyOf.shift(),
        "Read 404",
    ],
    "an error's status changed": [
        (d) => {
            const { responses } = d.paths["/Sample/Read"].post;
            responses[410] = responses[404];
            delete responses[404];
        },
        "Read 404",
    ],
    "an error's kind changed": [(d) => (schemas(d).NotThere["x-porelo-kind"] = "refused"), "NotThere"],
    "a stream removed": [(d) => delete d.paths["/Sample/Read"].post["x-porelo-stream"], "Read"],
    "a stream changed": [(d) => (d.paths["/Sample/Read"].post["x-porelo-stream"] = "only"), "Read"],
    "the access of a call changed": [(d) => (d.paths["/Sample/Stop"].post["x-mcp-access"] = "write"), "Stop", marked],
    "the access of a call taken away": [(d) => delete d.paths["/Sample/Stop"].post["x-mcp-access"], "Stop", marked],
    "the right a call needs changed": [(d) => (d.paths["/Sample/Stop"].post["x-needs-right"] = "other"), "Stop", marked],
    "the right a call needs taken away": [(d) => delete d.paths["/Sample/Stop"].post["x-needs-right"], "Stop", marked],
    "a call closed to tasks": [(d) => (d.paths["/Sample/Read"].post["x-porelo-task"] = "false the person's"), "Read"],
    "a function removed": [(d) => d["x-porelo-contract"].functions.pop(), "stop"],
    "a function made mandatory": [(d) => (d["x-porelo-contract"].functions[1].mandatory = true), "stop"],
    "a mandatory function made optional": [(d) => (d["x-porelo-contract"].functions[0].mandatory = false), "read"],
    "a new function that is mandatory": [
        (d) => d["x-porelo-contract"].functions.push({ name: "new", mandatory: true, since: 1, calls: [] }),
        "new",
    ],
    "an optional member of a request made required": [(d) => schemas(d).ReadRequest.required.push("note"), "ReadRequest.note"],
    "a new required member in a request": [
        (d) => {
            members(d, "ReadRequest").now = text();
            schemas(d).ReadRequest.required.push("now");
        },
        "ReadRequest.now",
    ],
    "a new required member in what both sides write": [
        (d) => {
            members(d, "Shared").now = text();
            schemas(d).Shared.required.push("now");
        },
        "Shared.now",
    ],
    "a query made required": [(d) => (d.components.parameters.Page.required = true), "Read page"],
    "a type changed": [(d) => (members(d, "Row").id.type = "string"), "Row.id"],
    "a type changed inside a list": [(d) => (members(d, "ReadAnswer").rows.items = text()), "ReadAnswer.rows[]"],
    "a member of an answer made optional": [(d) => (schemas(d).ReadAnswer.required = ["rows"]), "ReadAnswer.state"],
    "a member of an answer made nullable": [
        (d) => (members(d, "ReadAnswer").late = { anyOf: [text(), { type: "null" }] }),
        "ReadAnswer.late",
    ],
    "null no longer taken in a request": [(d) => (members(d, "ReadRequest").clear = text()), "ReadRequest.clear"],
    "a word added to a closed list an answer holds": [(d) => members(d, "ReadAnswer").state.enum.push("new"), "ReadAnswer.state"],
    "a word removed from a closed list a request holds": [(d) => members(d, "ReadRequest").order.enum.pop(), "ReadRequest.order"],
    "a word added to a closed list both sides write": [(d) => members(d, "Shared").kind.enum.push("new"), "Shared.kind"],
    "a word removed from a closed list both sides write": [(d) => members(d, "Shared").kind.enum.pop(), "Shared.kind"],
    "a text that names its words and takes fewer characters": [
        (d) => {
            schemas(d).Mark = { type: "string", "x-porelo-words": ["x"], maxLength: 3 };
            members(d, "ReadRequest").note = ref("Mark");
        },
        "ReadRequest.note",
    ],
    "a bound of a request made tighter": [(d) => (members(d, "ReadRequest").name.maxLength = 5), "ReadRequest.name"],
    "a change the check has no rule for": [(d) => (members(d, "ReadAnswer").late["x-porelo-new"] = true), "ReadAnswer.late"],
    "the function of an input changed": [
        (d) => (members(d, "ReadRequest").hint["x-porelo-function"] = "other"),
        "ReadRequest.hint",
    ],
    "the function of an input taken away": [
        (d) => delete members(d, "ReadRequest").hint["x-porelo-function"],
        "ReadRequest.hint",
    ],
    "what an absent member reads as turned round": [(d) => (members(d, "ReadAnswer").weak.default = false), "ReadAnswer.weak", filled],
    "a default that is no longer read for an absent member": [
        (d) => delete members(d, "ReadAnswer").weak["x-porelo-absent"],
        "ReadAnswer.weak",
        filled,
    ],
    "a word added to a document's closed list": [(d) => members(d, "ReadRequest").order.enum.push("new"), "ReadRequest.order", documents],
    "a member of a document made optional": [(d) => (schemas(d).Row.required = []), "Row.id", documents],
    "a new required member of a document": [
        (d) => {
            members(d, "Row").now = text();
            schemas(d).Row.required.push("now");
        },
        "Row.now",
        documents,
    ],
};
const added = {
    "a call that names its access": [(d) => (d.paths["/Sample/Read"].post["x-mcp-access"] = "read"), "Read"],
    "a call that names the right it needs": [(d) => (d.paths["/Sample/Read"].post["x-needs-right"] = "decide"), "Read"],
    "a call opened to tasks": [(d) => delete d.paths["/Sample/Stop"].post["x-porelo-task"], "Stop", closed],
    "a new call": [
        (d) => (d.paths["/Sample/Go"] = { post: { operationId: "Go", responses: { 200: { description: "Done." } } } }),
        "/Sample/Go",
    ],
    "a new optional member of a request": [(d) => (members(d, "ReadRequest").now = text()), "ReadRequest.now"],
    "a new required member of an answer": [
        (d) => {
            members(d, "ReadAnswer").now = text();
            schemas(d).ReadAnswer.required.push("now");
        },
        "ReadAnswer.now",
    ],
    "a new error": [
        (d) => {
            schemas(d).Busy = { type: "object", properties: {}, "x-porelo-kind": "unavailable" };
            d.paths["/Sample/Read"].post.responses[503] = { description: "Busy.", ...json(ref("Busy")) };
        },
        "Read 503",
    ],
    "a new optional function": [
        (d) => d["x-porelo-contract"].functions.push({ name: "new", mandatory: false, since: 1, calls: [] }),
        "new",
    ],
    "a function named at an input that had none": [
        (d) => (members(d, "ReadRequest").note["x-porelo-function"] = "read"),
        "ReadRequest.note",
    ],
    "a text that names its words": [
        (d) => {
            schemas(d).Mark = { type: "string", "x-porelo-words": ["x"] };
            members(d, "ReadRequest").note = ref("Mark");
        },
        "ReadRequest.note",
    ],
    "a word added to an open list": [(d) => members(d, "ReadAnswer").mark["x-porelo-words"].push("z"), "ReadAnswer.mark"],
    "a word added to a closed list only a request holds": [(d) => members(d, "ReadRequest").order.enum.push("new"), "ReadRequest.order"],
    "a required member of a request made optional": [(d) => (schemas(d).ReadRequest.required = []), "ReadRequest.name"],
    "a new optional query": [
        (d) => d.paths["/Sample/Stop"].post.parameters.push({ name: "now", in: "query", required: false, schema: text() }),
        "Stop now",
    ],
};

/** What each number is told by: the finding at the version before, and which versions let the change through. */
for (const [kinds, number, minorIsEnough] of [
    [breaking, "major", false],
    [added, "minor", true],
]) {
    for (const [name, [change, place, base = sample]] of Object.entries(kinds)) {
        test(`${name} asks for a new ${number}`, () => {
            const changed = (version) => {
                const document = base();
                change(document);
                return at(document, version);
            };
            const same = run(changed("1.0"), { "sample/1.0.json": base() });
            assert.equal(same.status, 1);
            const told = same.lines.filter((line) => line.startsWith(`sample: ${place}: `));
            assert.ok(told.some((line) => line.endsWith(`: the ${number} must rise`)), same.lines.join("\n"));
            if (minorIsEnough) assert.ok(!same.lines.some((line) => line.endsWith("the major must rise")), same.lines.join("\n"));

            const minor = run(changed("1.1"), { "sample/1.0.json": base(), "sample/1.1.json": changed("1.1") });
            assert.equal(minor.status, minorIsEnough ? 0 : 1, minor.lines.join("\n"));
            const major = run(changed("2.0"), { "sample/1.0.json": base(), "sample/2.0.json": changed("2.0") });
            assert.deepEqual(major.lines, []);
            assert.equal(major.status, 0);
        });
    }
}

test("changed words and x-mcp ask for nothing", () => {
    const now = sample();
    now.info.description = "Other words.";
    now.paths["/Sample/Read"].post.description = "Other words.";
    now.paths["/Sample/Read"].post["x-mcp"] = "false no more";
    members(now, "Row").id.description = "Other words.";
    assert.deepEqual(run(now, { "sample/1.0.json": sample() }).lines, []);
});

test("another reason why a call is not for a task asks for nothing", () => {
    const now = closed();
    now.paths["/Sample/Stop"].post["x-porelo-task"] = "false another reason";
    assert.deepEqual(run(now, { "sample/1.0.json": closed() }).lines, []);
});

test("a member named description is a member, not words", () => {
    const now = sample();
    members(now, "Row").description = text();
    const before = structuredClone(now);
    delete members(now, "Row").description;
    const { lines } = run(now, { "sample/1.0.json": before });
    assert.deepEqual(lines, ["sample: Row.description: the member is removed: the major must rise"]);
});

test("a contract is held to the highest baseline of its major", () => {
    const old = sample();
    delete members(old, "ReadAnswer").late;
    const between = at(sample(), "1.10");
    const now = at(sample(), "1.10");
    delete members(now, "ReadAnswer").late;
    const { status, lines } = run(now, { "sample/1.0.json": old, "sample/1.9.json": at(sample(), "1.9"), "sample/1.10.json": between });
    assert.equal(status, 1);
    assert.match(lines.join("\n"), /ReadAnswer\.late: the member is removed: the major must rise/);
});

const refused = {
    "a contract without a baseline": [sample(), {}, /^sample: .*no baseline/],
    "a new version without a baseline of its own": [at(sample(), "1.1"), { "sample/1.0.json": sample() }, /^sample: 1\.1: .*no baseline.*--write/],
    "a baseline whose contract is gone": [sample(), { "sample/1.0.json": sample(), "gone/1.0.json": sample() }, /^gone: .*no contract/],
    "a version lower than its baseline": [sample(), { "sample/1.0.json": sample(), "sample/1.1.json": at(sample(), "1.1") }, /^sample: 1\.0: .*lower.*1\.1/],
    "a major lower than its baseline": [sample(), { "sample/1.0.json": sample(), "sample/2.0.json": at(sample(), "2.0") }, /^sample: 1\.0: .*lower.*2\.0/],
    "a version that is not MAJOR.MINOR": [at(sample(), "1.0.0"), { "sample/1.0.json": sample() }, /^sample: 1\.0\.0: /],
    "a baseline named for another version": [sample(), { "sample/1.0.json": at(sample(), "1.1") }, /^sample: baselines\/sample\/1\.0\.json: /],
    "a file among the baselines that is none": [sample(), { "sample/1.0.json": sample(), "sample/old.json": sample() }, /^sample: baselines\/sample\/old\.json: /],
};
for (const [name, [now, baselines, line]] of Object.entries(refused)) {
    test(`${name} is refused`, () => {
        const { status, lines } = run(now, baselines);
        assert.equal(status, 1);
        assert.ok(lines.some((each) => line.test(each)), lines.join("\n"));
    });
}

test("--write makes the missing baseline and leaves one that stands", () => {
    const now = at(sample(), "1.1");
    members(now, "Row").now = text();
    const { status, written } = run(now, { "sample/1.0.json": sample() }, ["--write"]);
    assert.equal(status, 0);
    assert.deepEqual(JSON.parse(written), now);
    const changed = sample();
    members(changed, "Row").now = text();
    const kept = run(changed, { "sample/1.0.json": sample() }, ["--write"]);
    assert.equal(kept.status, 1);
    assert.deepEqual(JSON.parse(kept.written), sample());
});

test("--write makes no baseline of a version that hides a break", () => {
    const now = at(sample(), "1.1");
    delete members(now, "Row").id;
    const { status, written } = run(now, { "sample/1.0.json": sample() }, ["--write"]);
    assert.equal(status, 1);
    assert.equal(written, undefined);
});
