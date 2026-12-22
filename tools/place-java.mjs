// Gives each generated file its class's name and its imports. Usage: place-java.mjs <prepared folder> <package> <generated folder>
import { readFileSync, writeFileSync } from "node:fs";
import { join } from "node:path";
const [prepared, pkg, generated] = process.argv.slice(2);
const base = "org.fuin.porelo.contracts.base.", http = "org.fuin.porelo.contracts.http.";
const known = { IOException: "java.io.", Serial: "java.io.", Arrays: "java.util.", Collections: "java.util.",
    LinkedHashMap: "java.util.", LinkedHashSet: "java.util.", List: "java.util.", Map: "java.util.", Objects: "java.util.",
    Set: "java.util.", Predicate: "java.util.function.", Nullable: "org.jspecify.annotations." };
for (const n of ["Contract", "DraftReading", "Function", "Given", "Reading", "Shape", "Shapes", "WireRecord"]) known[n] = base;
for (const n of ["Allowed", "Answers", "Call", "CallFailedException", "ContractException", "ContractOperation", "ErrorKind",
    "Guard", "HttpClient", "Limits", "OperationRoutes"]) known[n] = http;
const { classes: names, common } = JSON.parse(readFileSync(join(prepared, `${pkg}.names`), "utf8"));
for (const [n, p] of Object.entries(common)) known[n] ??= p;
for (const [key, name] of Object.entries(names)) {
    const body = readFileSync(join(generated, "src/main/java", ...pkg.split("."), `${key}.java`), "utf8");
    const code = body.replace(/\/\*[\s\S]*?\*\//g, "").replace(/"(?:[^"\\]|\\.)*"/g, "");
    const imports = Object.entries(known).filter(([n]) => n !== name && new RegExp(`(?<![\\w.])${n}\\b`).test(code))
        .map(([n, p]) => `import ${p}${n};`).sort().join("\n");
    writeFileSync(join(prepared, "java", ...pkg.split("."), `${name}.java`), `${body.replace("//IMPORTS", imports).trimEnd()}\n`);
}
