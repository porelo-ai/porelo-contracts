// Joins the daemon's parts into one 3.1 document, and the same without what a task is not offered.
// Usage: join-daemon.mjs <openapi 3.1 folder> <person's file> <task's file>
import { readFileSync, writeFileSync } from "node:fs";
import { join, dirname } from "node:path";
import { fileURLToPath } from "node:url";

const [openapi, person, task] = process.argv.slice(2);
const here = dirname(fileURLToPath(import.meta.url));
const { contracts, apart } = JSON.parse(readFileSync(join(here, "contracts.json"), "utf8")).daemon;
// What another socket serves has no place in porelod's own document.
const parts = contracts.filter((name) => !apart.includes(name));
const problems = [];
const joined = {
    openapi: "3.1.0",
    info: { title: "Porelo", version: "", description: "What porelod serves, all contracts in one document." },
    paths: {},
    components: { schemas: {} },
    "x-porelo-contracts": [],
};
const seen = new Map();
for (const part of parts) {
    const api = JSON.parse(readFileSync(join(openapi, `${part}.json`), "utf8"));
    joined["x-porelo-contracts"].push({ ...api["x-porelo-contract"], version: api.info.version });
    // TaskControl carries Info, so its version is the document's.
    if (part === "task-control") joined.info.version = api.info.version;
    for (const [path, item] of Object.entries(api.paths ?? {})) {
        if (joined.paths[path]) problems.push(`${path} stands in ${part} and in another part`);
        joined.paths[path] = item;
        for (const operation of Object.values(item)) {
            const id = operation?.operationId;
            if (id === undefined) continue;
            if (seen.has(id)) problems.push(`the operationId ${id} stands in ${seen.get(id)} and in ${part}`);
            seen.set(id, part);
        }
    }
    for (const [name, schema] of Object.entries(api.components?.schemas ?? {})) {
        const known = joined.components.schemas[name];
        if (known && JSON.stringify(known) !== JSON.stringify(schema)) {
            problems.push(`the schema ${name} of ${part} differs from another part's`);
        }
        joined.components.schemas[name] = schema;
    }
}
const functions = new Set(joined["x-porelo-contracts"].flatMap((contract) => contract.functions.map(({ name }) => name)));
for (const [name, schema] of Object.entries(joined.components.schemas)) {
    for (const [member, { "x-porelo-function": wanted }] of Object.entries(schema.properties ?? {})) {
        if (wanted === undefined || functions.has(wanted)) continue;
        problems.push(`${name}.${member} names the function ${wanted}, which no part has`);
    }
}
if (problems.length) {
    console.error(problems.join("\n"));
    process.exit(1);
}

/** Leaves out every member marked as not offered to a task. */
const offered = (value) => {
    if (Array.isArray(value)) return value.map(offered);
    if (value === null || typeof value !== "object") return value;
    const copy = {};
    for (const [key, each] of Object.entries(value)) {
        if (key === "properties") {
            const kept = Object.entries(each).filter(([, member]) => !String(member["x-porelo-task"] ?? "").startsWith("false"));
            copy[key] = Object.fromEntries(kept.map(([name, member]) => [name, offered(member)]));
        } else {
            copy[key] = offered(each);
        }
    }
    if (value.properties && value.required) {
        copy.required = value.required.filter((name) => name in copy.properties || !(name in value.properties));
        if (copy.required.length === 0) delete copy.required;
    }
    return copy;
};
writeFileSync(person, `${JSON.stringify(joined, null, 1)}\n`);
writeFileSync(task, `${JSON.stringify(offered(joined), null, 1)}\n`);
