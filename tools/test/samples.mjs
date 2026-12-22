// The sample contract for the tests of the scripts: a copy of the scripts beside a contracts.json of their own.
import { spawnSync } from "node:child_process";
import { copyFileSync, mkdirSync, mkdtempSync, readFileSync, rmSync, writeFileSync } from "node:fs";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { fileURLToPath } from "node:url";

export const root = fileURLToPath(new URL("../..", import.meta.url));

/** Gives `use` a folder with the scripts in tools/, the templates, and `documents` in openapi/ as one jar's contracts. */
export function withSample(jar, documents, use) {
    const folder = mkdtempSync(join(tmpdir(), "contracts-test-"));
    try {
        for (const made of ["tools", "openapi", "templates/java"]) mkdirSync(join(folder, made), { recursive: true });
        for (const script of ["prepare-java.mjs", "place-java.mjs", "join-daemon.mjs", "generate-java.sh"]) {
            copyFileSync(join(root, "tools", script), join(folder, "tools", script));
        }
        const contracts = Object.keys(documents);
        writeFileSync(join(folder, "tools", "contracts.json"),
            JSON.stringify({ [jar]: { package: "org.fuin.sample", contracts, apart: [] } }));
        for (const [name, document] of Object.entries(documents)) {
            writeFileSync(join(folder, "openapi", `${name}.json`), JSON.stringify(document));
        }
        return use(folder);
    } finally {
        rmSync(folder, { recursive: true });
    }
}

/** The sample contract, changed by `change`, which gets the document and its schemas. */
export function sample(change = () => {}) {
    const document = JSON.parse(readFileSync(join(root, "tools/test/openapi/sample.json"), "utf8"));
    // Dart takes a call that answers nothing; in the contracts every answer is a model.
    document.components.schemas.NothingAnswer = { type: "object" };
    document.paths["/Sample/Nothing"].post.responses[200].content =
        { "application/json": { schema: { $ref: "#/components/schemas/NothingAnswer" } } };
    change(document, document.components.schemas);
    return document;
}

export const node = (...args) => spawnSync(process.execPath, args, { encoding: "utf8" });
