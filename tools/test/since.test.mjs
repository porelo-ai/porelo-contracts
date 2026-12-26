// A new major starts at minor 0: what an earlier major added later is there from its beginning.
import assert from "node:assert/strict";
import { readFileSync, readdirSync } from "node:fs";
import { test } from "node:test";

const folder = new URL("../../generated/openapi/3.1/", import.meta.url);
const documents = readdirSync(folder)
    .filter((name) => name.endsWith(".json"))
    .map((name) => JSON.parse(readFileSync(new URL(name, folder), "utf8")));

/** Each function and call of a contract that says it came with a minor above the contract's own. */
function above({ info, paths = {}, "x-porelo-contract": contract = {} }) {
    const minor = Number(info.version.split(".")[1]);
    const functions = (contract.functions ?? []).map((one) => [one.name, one.since ?? 0]);
    const calls = Object.values(paths)
        .flatMap((item) => Object.values(item))
        .map((one) => [one.operationId, one["x-porelo-since"] ?? 0]);
    return [...functions, ...calls].filter(([, since]) => since > minor).map(([name]) => `${info.title}: ${name}`);
}

// Harm: an adapter that serves the function is refused at its start, for a function its version cannot have.
test("no function and no call comes with a minor its contract has not reached", () => {
    assert.ok(documents.some((one) => one["x-porelo-contract"]?.functions?.some((each) => each.since > 0)), "none is read");
    assert.deepEqual(documents.flatMap(above), []);
});
