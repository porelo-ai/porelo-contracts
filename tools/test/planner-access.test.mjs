// What a grant by access rests on: each operation of the planner a task may call says once whether it reads or writes.
import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { test } from "node:test";

const read = (path) => readFileSync(new URL(`../../${path}`, import.meta.url), "utf8");
const document = JSON.parse(read("generated/openapi/3.1/planner.json"));
const source = read("spec/planner/main.tsp");

/** Each fault of a description, by the operation it is about. */
function faults(paths) {
    const found = [];
    for (const [method, operation] of Object.values(paths).flatMap((item) => Object.entries(item))) {
        const [open, access] = [operation["x-mcp"] === true, operation["x-mcp-access"]];
        const task = operation["x-porelo-task"];
        if (task !== undefined && !(open && /^false \S/.test(task))) found.push(`${operation.operationId}: no such mark for tasks`);
        if (open && !["read", "write"].includes(access)) found.push(`${operation.operationId}: no access`);
        if (!open && access !== undefined) found.push(`${operation.operationId}: an access and closed to tasks`);
        if (method === "get" && access === "write") found.push(`${operation.operationId}: a GET that writes`);
    }
    return found;
}

/** How often the source marks an operation: of two marks at one operation the description keeps one, unseen. */
const marks = (text) => text.match(/@extension\(\s*"x-mcp-access"/g)?.length ?? 0;
const open = (paths) => Object.values(paths).flatMap((item) => Object.values(item)).filter((one) => one["x-mcp"] === true);

test("each operation a task may call has exactly one access, and no GET writes", () => {
    assert.ok(open(document.paths).length > 0);
    assert.deepEqual(faults(document.paths), []);
    assert.equal(marks(source), open(document.paths).length);
});

test("an operation without an access, a GET that writes and an access of a closed operation are each told", () => {
    const operation = (more) => ({ operationId: "one", "x-mcp": true, "x-mcp-access": "read", ...more });
    assert.deepEqual(faults({ "/one": { get: operation() } }), []);
    assert.deepEqual(faults({ "/one": { post: operation({ "x-mcp-access": undefined }) } }), ["one: no access"]);
    assert.deepEqual(faults({ "/one": { post: operation({ "x-mcp-access": "other" }) } }), ["one: no access"]);
    assert.deepEqual(faults({ "/one": { get: operation({ "x-mcp-access": "write" }) } }), ["one: a GET that writes"]);
    assert.deepEqual(faults({ "/one": { get: operation({ "x-mcp": "false" }) } }), ["one: an access and closed to tasks"]);
});

test("attachFile alone is kept from a task, and a mark of another form or at a closed operation is told", () => {
    const kept = open(document.paths).filter((one) => one["x-porelo-task"] !== undefined);
    assert.deepEqual(kept.map((one) => one.operationId), ["attachFile"]);
    const one = (more) => faults({ "/one": { get: { operationId: "one", "x-mcp": true, "x-mcp-access": "read", ...more } } });
    assert.deepEqual(one({ "x-porelo-task": "false so" }), []);
    const told = ["one: no such mark for tasks"];
    assert.deepEqual(one({ "x-porelo-task": "true" }), told);
    assert.deepEqual(one({ "x-porelo-task": "false " }), told);
    assert.deepEqual(one({ "x-mcp": "false so", "x-mcp-access": undefined, "x-porelo-task": "false so" }), told);
});

test("a second access at an operation is counted", () => {
    const mark = '@extension("x-mcp-access", "read")\n';
    assert.equal(marks(source.replace(mark, mark + mark)), marks(source) + 1);
});

// Harm: a task without the right changes a plan, or an agent gets the person's own call on the same path.
test("only the assistant's two calls need the right plan, and the person's inputs stay closed to agents", () => {
    const needing = open(document.paths).filter((one) => one["x-needs-right"] === "plan");
    assert.deepEqual(needing.map((one) => [one.operationId, one["x-mcp-access"]]),
        [["changePlanInputs", "write"], ["splitStory", "write"]]);
    const { patch, post } = document.paths["/projects/{project}/plans/{plan}/inputs"];
    assert.equal(post.operationId, "changePlanInputs");
    assert.notEqual(patch["x-mcp"], true);
});
