// What the joined daemon document refuses, and that a task's differs from it in the marked members alone.
import assert from "node:assert/strict";
import { mkdtempSync, readFileSync, rmSync } from "node:fs";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { test } from "node:test";
import { node, root, sample, withSample } from "./samples.mjs";

/** Joins the sample with a second contract that has calls and models of its own but for `change`. */
function joined(change) {
    const second = sample((document) => {
        document["x-porelo-contract"].contract = "Second";
        document.paths = Object.fromEntries(Object.entries(document.paths).map(([path, item]) => {
            item.post.operationId = `Second${item.post.operationId}`;
            return [path.replace("/Sample/", "/Second/"), item];
        }));
    });
    change(second);
    return withSample("daemon", { sample: sample(), second }, (folder) =>
        node(join(folder, "tools/join-daemon.mjs"), join(folder, "openapi"), join(folder, "person"), join(folder, "task")));
}

test("two parts with calls of their own are joined", () => assert.equal(joined(() => {}).status, 0));

test("an operationId met twice is refused, as one tool would then make the other's call", () => {
    const { status, stderr } = joined((second) => (second.paths["/Second/Read"].post.operationId = "Read"));
    assert.equal(status, 1);
    assert.match(stderr, /operationId Read stands in sample and in second/);
});

test("a schema met twice with other contents is refused, as one part would be read by the other's", () => {
    const { status, stderr } = joined((second) => (second.components.schemas.Fault.properties.place.type = "integer"));
    assert.equal(status, 1);
    assert.match(stderr, /schema Fault of second differs/);
});

test("an input that names a function no part has is refused, as no caller could tell whether it is offered", () => {
    const { status, stderr } = joined((second) =>
        (Object.values(second.components.schemas).find((schema) => schema.properties).properties.wanted =
            { type: "string", "x-porelo-function": "Nowhere" }));
    assert.equal(status, 1);
    assert.match(stderr, /\.wanted names the function Nowhere, which no part has/);
});

test("an input of Start and of CanStart names the same function in both", () => {
    const { components } = JSON.parse(readFileSync(join(root, "generated/openapi/daemon.json"), "utf8"));
    const [start, canStart] = ["StartRequest", "CanStartRequest"].map((name) => components.schemas[name].properties);
    const marks = (members) => Object.entries(members).map(([name, member]) => [name, member["x-porelo-function"]]);
    assert.equal(marks(start).filter(([, name]) => name).length, 27);
    assert.deepEqual(marks(canStart), marks(canStart).map(([name]) => [name, start[name]["x-porelo-function"]]));
});

test("the task's document lacks exactly the members marked as not offered to a task", () => {
    const folder = mkdtempSync(join(tmpdir(), "join-daemon-"));
    try {
        const [person, task] = ["person.json", "task.json"].map((name) => join(folder, name));
        const { status, stderr } = node(join(root, "tools/join-daemon.mjs"), join(root, "generated/openapi/3.1"), person, task);
        assert.equal(status, 0, stderr);
        const expected = JSON.parse(readFileSync(person, "utf8"));
        const taken = [];
        for (const [name, schema] of Object.entries(expected.components.schemas)) {
            for (const [member, { "x-porelo-task": mark }] of Object.entries(schema.properties ?? {})) {
                if (mark === undefined) continue;
                assert.match(mark, /^false ./);
                taken.push(`${name}.${member}`);
                delete schema.properties[member];
                schema.required = schema.required?.filter((each) => each !== member);
                if (!schema.required?.length) delete schema.required;
            }
        }
        const start = ["allRepositories", "certificateMeantToEnd", "conversation", "display", "endWithAgent", "given", "hostDirectory",
            "hostDirectoryAccepted", "online", "readOnly", "runtimeNoticeShown", "stopOnExit", "waitForSignIn"];
        assert.deepEqual(taken.sort(), ["ListAnswer.starts", ...start.map((name) => `StartRequest.${name}`), "WatchAnswer.starts"]);
        const offered = readFileSync(task, "utf8");
        assert.deepEqual(JSON.parse(offered), expected);
        assert.doesNotMatch(offered, /x-porelo-task/);
    } finally {
        rmSync(folder, { recursive: true });
    }
});

test("a task is offered toolGrants at Start, and neither SignFor nor ToolsGranted as a tool", () => {
    const { components, paths } = JSON.parse(readFileSync(join(root, "generated/openapi/daemon-task.json"), "utf8"));
    assert.ok(components.schemas.StartRequest.properties.toolGrants);
    for (const name of ["SignFor", "ToolsGranted"]) {
        assert.match(String(paths[`/TaskCertificates/${name}`].post["x-mcp"]), /^false /, name);
    }
});
