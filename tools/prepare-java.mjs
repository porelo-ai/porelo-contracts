// Turns the 3.1 files of one jar's contracts into the generator's input: every Java file becomes one schema whose
// x-java member holds what the template prints. Usage: prepare-java.mjs <openapi folder> <jar> <out folder>
import { mkdirSync, readFileSync, writeFileSync } from "node:fs";
import { join, dirname } from "node:path";
import { fileURLToPath } from "node:url";

const [openapi, jarName, out] = process.argv.slice(2);
const here = dirname(fileURLToPath(import.meta.url));
const jar = JSON.parse(readFileSync(join(here, "contracts.json"), "utf8"))[jarName];
if (!jar) throw new Error(`no jar ${jarName}`);
const RESERVED = new Set(`abstract assert boolean break byte case catch char class const continue default do double else
enum extends final finally float for goto if implements import instanceof int interface long native new package private
protected public return short static strictfp super switch synchronized this throw throws transient try void volatile
while true false null _ toString hashCode getClass notify notifyAll wait clone finalize builder toBuilder toDocument toJson`.split(/\s+/));
// Names generated code itself uses without their package; a class of such a name gets a "_", as a reserved word does.
const TAKEN = new Set(`List Map Set Objects Arrays Collections LinkedHashMap LinkedHashSet Predicate IOException Serial Nullable
Given Reading DraftReading Shape Shapes WireRecord Contract Function Allowed Answers Call CallFailedException ContractException
ContractOperation ErrorKind Guard HttpClient Limits OperationRoutes String Long Double Boolean Object Override
UnsupportedOperationException NullPointerException Builder Draft`.split(/\s+/));
const KINDS = new Set(["refused", "unknown", "conflict", "invalid", "failed", "not-supported", "unavailable"]);
const problems = [];

const java = (name) => {
    const plain = name.replace(/[^A-Za-z0-9_]+(.)?/g, (_, c) => (c ?? "").toUpperCase());
    const safe = /^[0-9]/.test(plain) ? `_${plain}` : plain;
    // The last ones are the templates' own local names.
    return RESERVED.has(safe) || /^(members_|document_|SHAPE|EMPTY|each[0-9]+)$/.test(safe) ? `${safe}_` : safe;
};
const upper = (name) => name[0].toUpperCase() + name.slice(1);
const classOf = (name) => {
    const cls = upper(java(name));
    return TAKEN.has(cls) ? `${cls}_` : cls;
};
const lower = (name) => name[0].toLowerCase() + name.slice(1);
const constant = (word) => {
    const c = word.replace(/([a-z0-9])([A-Z])/g, "$1_$2").replace(/[^A-Za-z0-9]+/g, "_").toUpperCase();
    return c === "" ? "NONE" : /^[0-9]/.test(c) ? `_${c}` : c;
};
const text = (s) => JSON.stringify(s).replace(/[\u007f-\uffff]/g, (c) => `\\u${c.charCodeAt(0).toString(16).padStart(4, "0")}`);

/** Words for Javadoc, wrapped later by the formatter. */
const doc = (words, fallback) => {
    const s = (words ?? "").trim() || fallback;
    return s.replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;").replace(/@/g, "&#64;")
        .replace(/\*\//g, "*&#47;").replace(/\\u/g, "&#92;u").split(/\n\s*\n/)
        .map((p, i) => (i ? "<p>" : "") + p.split("\n").map((l) => l.trim()).join("\n")).join("\n\n").split("\n");
};
const inline = (words, fallback) => doc(words, fallback).filter((l) => l !== "").map((l) => l.replace(/^<p>/, "")).join("\n        ").split("\n");

const refName = (ref) => ref.replace("#/components/schemas/", "");
const isNull = (s) => s?.type === "null";
const WORDS_ALONE = /^(description|title|default|deprecated|examples?|x-.*)$/;
const isFree = (s) => Object.keys(s).every((key) => WORDS_ALONE.test(key));
/** Takes "or null" off a schema, however it is written. */
const strip = (s) => {
    // A schema that says nothing takes null too.
    if (isFree(s)) return { schema: s, nullable: true };
    if (Array.isArray(s.type) && s.type.includes("null")) {
        const rest = s.type.filter((t) => t !== "null");
        return { schema: { ...s, type: rest.length === 1 ? rest[0] : rest }, nullable: true };
    }
    const any = s.anyOf ?? s.oneOf;
    if (any?.some(isNull)) {
        const rest = any.filter((x) => !isNull(x));
        const { anyOf, oneOf, ...outer } = s;
        return { schema: rest.length === 1 ? { ...outer, ...rest[0] } : { ...outer, anyOf: rest }, nullable: true };
    }
    return { schema: s, nullable: false };
};

function load(contract) {
    const file = join(openapi, `${contract}.json`);
    const api = JSON.parse(readFileSync(file, "utf8").replaceAll("#/components/schemas/Porelo.Common.", "#/components/schemas/"));
    const schemas = {};
    for (const [name, schema] of Object.entries(api.components?.schemas ?? {})) {
        const shared = name.startsWith("Porelo.Common.");
        const plain = shared ? name.slice("Porelo.Common.".length) : name;
        if (schemas[plain]) problems.push(`${contract}: ${plain} is a shared model and one of its own`);
        schemas[plain] = shared ? { ...schema, "x-porelo-common": true } : schema;
    }
    if (api.components) api.components.schemas = schemas;
    return api;
}

const loaded = jar.contracts.map((name) => ({ name, api: load(name) }));
for (const { name: contract, api } of loaded) {
    const schemas = api.components?.schemas ?? {};
    const answered = new Set(jar.recordsOnly ? [] : Object.values(api.paths ?? {}).flatMap((item) => Object.values(item))
        .flatMap((op) => Object.entries(op?.responses ?? {})).filter(([status]) => !/^2/.test(status))
        .flatMap(([, answer]) => [...JSON.stringify(answer).matchAll(/"\$ref":"#\/components\/schemas\/([^"]+)"/g)].map((m) => m[1])));
    for (const [name, schema] of Object.entries(schemas)) {
        const kind = schema["x-porelo-kind"];
        const { error, parameters } = schema.properties ?? {};
        const looksLikeOne = parameters !== undefined && (error?.enum?.length === 1 || error?.const !== undefined);
        if (kind === undefined && (answered.has(name) || looksLikeOne)) problems.push(`${contract}: the error ${name} has no x-porelo-kind`);
        if (kind !== undefined && !KINDS.has(kind)) problems.push(`${contract}: the error ${name} has the unknown kind ${kind}`);
    }
}
const common = {};
for (const { api } of loaded) {
    for (const [name, schema] of Object.entries(api.components?.schemas ?? {})) {
        if (!schema["x-porelo-common"]) continue;
        if (common[name] && JSON.stringify(common[name]) !== JSON.stringify(schema)) {
            problems.push(`${name} of the common models differs between two contracts`);
        }
        common[name] = schema;
    }
}

function emit(pkg, schemas, extras, isCommon) {
    const all = { ...common, ...schemas };
    const files = {};
    const models = {};
    const isRequest = (name) => all[name]?.["x-porelo-request"] === true;
    const isEnum = (s) => s.type === "string" && Array.isArray(s.enum);
    const isError = (s) => s["x-porelo-kind"] !== undefined;
    const isRecord = (s) => s.type === "object" && (s.properties !== undefined || s.additionalProperties === undefined ||
        s.additionalProperties === false || s.additionalProperties.not !== undefined || s.unevaluatedProperties !== undefined);
    const className = (name) => {
        const cls = classOf(name);
        const local = isCommon || !(name in common) || name in schemas;
        const where = local ? pkg : `${jar.package}.common`;
        const hidden = !local && Object.keys(schemas).some((n) => classOf(n) === cls);
        return hidden ? `${where}.${cls}` : cls;
    };

    /** The Java type of a value, its shape, its shape in a draft, and how it is written into a document. */
    function value(raw, where) {
        const { schema, nullable } = strip(raw);
        const one = plain(schema, where);
        return { ...one, nullable };
    }
    function plain(schema, where) {
        if (schema.$ref) {
            const name = refName(schema.$ref);
            const target = all[name];
            if (!target) {
                problems.push(`${where}: no schema ${name}`);
                return free("Object");
            }
            if (isEnum(target)) {
                const c = className(name);
                return { type: c, shape: `Shapes.word(${c}::of)`, draftType: c, draftShape: `Shapes.word(${c}::of)`,
                    write: (v) => `${v}.text()`, same: false };
            }
            if (isRecord(target)) {
                const c = className(name);
                const draft = isRequest(name);
                return { type: c, shape: `${c}.SHAPE`, draftType: draft ? `${c}.Draft` : c,
                    draftShape: draft ? `${c}.Draft.SHAPE` : `${c}.SHAPE`, write: (v) => `${v}.toDocument()`, same: false };
            }
            return plain(strip(target).schema, `${where} -> ${name}`);
        }
        if (schema.allOf?.length === 1) return plain({ ...schema.allOf[0] }, where);
        const types = [schema.type].flat();
        if (types.length > 1) problems.push(`${where}: a value of several types`);
        if (schema.anyOf || schema.oneOf) {
            const kinds = (schema.anyOf ?? schema.oneOf).map((s) => plain(s, where));
            if (kinds.every((k) => k.type === "String" || k.write && k.shape.startsWith("Shapes.word"))) return simple("String", "Shapes.TEXT");
            problems.push(`${where}: a union Java has no form for`);
            return free("Object");
        }
        if (types.includes("string")) return simple("String", "Shapes.TEXT");
        if (types.includes("integer")) return { ...simple("Long", "Shapes.WHOLE"), primitive: "long" };
        if (types.includes("number")) return { ...simple("Double", "Shapes.NUMBER"), primitive: "double" };
        if (types.includes("boolean")) return { ...simple("Boolean", "Shapes.TRUTH"), primitive: "boolean" };
        if (types.includes("array")) {
            const item = value(schema.items ?? {}, `${where}[]`);
            const entry = item.nullable ? `@Nullable ${item.type}`.replace(/^@Nullable (.*\.)([^.]+)$/, "$1@Nullable $2") : item.type;
            const open = schema["x-porelo-unreadable"] ? "listLeavingOut" : item.nullable ? "listWithNulls" : "list";
            return { type: `List<${entry}>`, shape: `Shapes.${open}(${item.shape})`,
                draftType: `List<${nullableType(item.draftType)}>`, draftShape: `Shapes.draftList(${item.draftShape})`,
                write: (v, d = 1) => item.same ? v : item.nullable
                    ? `Shapes.each(${v}, each${d} -> each${d} == null ? null : ${item.write(`each${d}`, d + 1)})`
                    : `Shapes.each(${v}, each${d} -> ${item.write(`each${d}`, d + 1)})`,
                same: item.same, copy: item.nullable ? (v) => `Shapes.copyWithNulls(${v})` : (v) => `List.copyOf(${v})` };
        }
        if (schema.type === "object" || schema.additionalProperties) {
            const extra = schema.additionalProperties ?? schema.unevaluatedProperties;
            if (extra && typeof extra === "object" && Object.keys(extra).length > 0) {
                const item = value(extra, `${where}{}`);
                if (item.nullable) problems.push(`${where}: a map whose values may be null`);
                return { type: `Map<String, ${item.type}>`, shape: `Shapes.map(${item.shape})`,
                    draftType: `Map<String, ${nullableType(item.draftType)}>`, draftShape: `Shapes.draftMap(${item.draftShape})`,
                    write: (v, d = 1) => item.same ? v : `Shapes.eachValue(${v}, each${d} -> ${item.write(`each${d}`, d + 1)})`,
                    same: item.same, copy: (v) => `Shapes.copy(${v})` };
            }
            if (schema.properties && Object.keys(schema.properties).length) problems.push(`${where}: an object without a name of its own`);
            return { ...simple("Map<String, @Nullable Object>", "Shapes.freeObject()"), copy: (v) => `Shapes.copy(${v})` };
        }
        if (!isFree(schema)) problems.push(`${where}: a form Java has none for`);
        return free("Object");
    }
    const simple = (type, shape) => ({ type, shape, draftType: type, draftShape: shape, write: (v) => v, same: true });
    const free = (type) => simple(type, "Shapes.FREE");
    const nullableType = (t) => {
        const angle = t.indexOf("<");
        const head = angle < 0 ? t : t.slice(0, angle);
        const dot = head.lastIndexOf(".");
        return dot < 0 ? `@Nullable ${t}` : `${t.slice(0, dot + 1)}@Nullable ${t.slice(dot + 1)}`;
    };

    function members(schema, where, taken = new Set()) {
        if (schema.allOf) problems.push(`${where}: members taken over from another model by allOf`);
        const required = new Set(schema.required ?? []);
        const seen = new Set();
        return Object.entries(schema.properties ?? {}).map(([wire, raw]) => {
            const v = value(raw, `${where}.${wire}`);
            const must = required.has(wire);
            const given = !must && v.nullable && raw["x-porelo-null"] !== "left-out";
            const leave = strip(raw).schema["x-porelo-unreadable"] ?? raw["x-porelo-unreadable"];
            if (leave !== undefined && leave !== "leave-out") problems.push(`${where}.${wire}: x-porelo-unreadable is ${leave}`);
            const absence = raw["x-porelo-absent"];
            const filled = absence !== undefined;
            if (filled && (absence !== "default" || must || v.type !== "Boolean" || v.nullable || leave || typeof raw.default !== "boolean")) {
                problems.push(`${where}.${wire}: x-porelo-absent is ${absence}, for an optional member that is true or false and has a default`);
            }
            const how = must ? (v.nullable ? "nullable" : "required") : given ? "given" : leave ? "readable" : "optional";
            const name = taken.has(java(wire)) ? `${java(wire)}_` : java(wire);
            if (seen.has(name)) problems.push(`${where}.${wire}: a second member named ${name} in Java`);
            seen.add(name);
            const inner = strip(raw).schema;
            const absent = (!must && !filled) || v.nullable;
            const type = given ? `@Nullable Given<${v.type}>` : absent ? nullableType(v.type) : v.primitive ?? v.type;
            const draftBase = given ? `Given<${v.draftType}>` : v.draftType;
            const written = (of) => given ? `Shapes.given(${of}, each0 -> ${v.write("each0")})`
                : must && v.nullable && !v.same ? `${of} == null ? null : ${v.write(of)}` : v.write(of);
            const list = raw["x-porelo-words"] ?? inner.items?.["x-porelo-words"] ?? inner["x-porelo-words"] ?? [];
            const copied = v.copy ? (given ? `${name} == null || ${name}.value() == null ? ${name} : Given.of(${v.copy(`${name}.value()`)})`
                : absent ? `${name} == null ? null : ${v.copy(name)}` : v.copy(name)) : undefined;
            return {
                name, wire: text(wire), type, absent, filled, fallback: String(raw.default), how, shape: v.shape, draftShape: v.draftShape,
                field: given ? `@Nullable Given<${v.type}>` : filled ? type : nullableType(v.type), draftType: nullableType(draftBase),
                mdoc: inline(raw.description ?? inner.description ?? all[refName(raw.$ref ?? "")]?.description,
                    `The member ${wire}.`).map((l) => l.trim()).join(" "),
                local: given ? `Given<${v.type}>` : v.type,
                must: must && !v.nullable, check: must && !v.nullable && !v.primitive && !v.copy,
                copies: copied !== undefined, copied: copied ?? "", putPresent: !must && !filled,
                put: written(`this.${name}`), putPlain: written(name),
                hasWords: list.length > 0, wordsClass: `${upper(name)}Words`,
                wordList: list.map((w) => ({ constant: constant(w), text: text(w), word: w || "empty" })),
            };
        });
    }
    function put(cls, java) {
        if (files[cls]) problems.push(`${pkg}: two files named ${cls}`);
        const key = `G${String(Object.keys(files).length).padStart(4, "0")}`;
        files[cls] = key;
        models[key] = { type: "object", properties: { x: { type: "string" } }, "x-java": { package: pkg, class: cls, ...java } };
    }

    for (const [name, schema] of Object.entries(isCommon ? common : schemas)) {
        if (!isCommon && name in common) continue;
        const cls = classOf(name);
        if (isEnum(schema)) {
            put(cls, { enum: { doc: doc(schema.description, `The words of ${name}.`),
                words: schema.enum.map((w) => ({ constant: constant(w), text: text(w), word: w || "empty" })) } });
            continue;
        }
        if (schema.type === "string" && schema["x-porelo-words"]?.length) {
            put(cls, { words: { doc: doc(schema.description, `The words of ${name}.`),
                wordList: schema["x-porelo-words"].map((w) => ({ constant: constant(w), text: text(w), word: w || "empty" })) } });
            continue;
        }
        if (isError(schema)) {
            if (jar.recordsOnly) continue;
            const ps = members(schema.properties.parameters ?? {}, `${name}.parameters`,
                new Set(["error", "status", "parameters", "typed"]));
            const wire = schema.properties.error.enum?.[0] ?? schema.properties.error.const ?? name;
            if (["InvalidParameter", "MethodNotFound", "StreamRequired"].includes(wire)) continue;
            put(cls, { error: { doc: doc(schema.description, `The error ${wire}.`), wireName: text(wire),
                kind: schema["x-porelo-kind"].replace(/-/g, "_").toUpperCase(), members: ps, any: ps.length > 0 } });
            continue;
        }
        if (!isRecord(schema)) continue;
        if (/Events$/.test(name) && schema.anyOf) continue;
        const ms = members(schema, name);
        put(cls, { record: { doc: doc(schema.description, `The record ${name}.`), members: ms, any: ms.length > 0,
            draft: isRequest(name) && jar.recordsOnly === true, compact: ms.some((m) => m.check || m.copies) } });
    }
    for (const [cls, java] of Object.entries(extras)) put(cls, java);
    if (Object.keys(files).length === 0) return;
    writeFileSync(join(out, `${pkg}.json`), JSON.stringify({ openapi: "3.1.0", info: { title: pkg, version: "1" }, paths: {},
        components: { schemas: models } }));
    writeFileSync(join(out, `${pkg}.names`), JSON.stringify({
        classes: Object.fromEntries(Object.entries(files).map(([c, k]) => [k, c])),
        common: isCommon ? {} : Object.fromEntries(Object.keys(common).map((n) => classOf(n))
            .filter((c) => !(c in files)).map((c) => [c, `${jar.package}.common.`])) }));
    const src = join(out, "java", ...pkg.split("."));
    mkdirSync(src, { recursive: true });
    writeFileSync(join(src, "package-info.java"), `/** Generated from ${isCommon ? "the models several contracts share" : `the contract ${extras.title ?? pkg}`}. */\n@NullMarked\npackage ${pkg};\n\nimport org.jspecify.annotations.NullMarked;\n`);
}

mkdirSync(out, { recursive: true });
function contractFiles(api) {
    const c = api["x-porelo-contract"];
    if (!c) throw new Error(`${api.info.title} names no x-porelo-contract`);
    const [major, minor] = api.info.version.split(".").map(Number);
    const calls = Object.entries(api.paths ?? {}).flatMap(([path, item]) => Object.entries(item)
        .filter(([, op]) => op?.operationId && path.startsWith(`/${c.contract}/`))
        .map(([, op]) => {
            const stream = op["x-porelo-stream"];
            if (![undefined, "once", "asked", "only"].includes(stream)) throw new Error(`${c.contract}.${op.operationId}: x-porelo-stream is ${stream}`);
            const id = op.operationId;
            const request = refName(op.requestBody.content["application/json"].schema.$ref);
            if (!op.responses?.["200"]?.content || !op.requestBody) throw new Error(`${c.contract}.${id}: a call has a request and an answer`);
            const answer = refName(op.responses["200"].content[stream === "only" && !op.responses["200"].content["application/json"]
                ? "text/event-stream" : "application/json"].schema.$ref ?? `${id}Answer`);
            const schema = api.components.schemas[request];
            return { id, constant: constant(id), method: java(lower(id)), callWire: text(id), request: classOf(request),
                answer: classOf(answer), streams: stream !== undefined && stream !== "once", asked: stream !== "only",
                only: stream === "only", function: text(op["x-porelo-function"] ?? ""),
                members: Object.keys(schema?.properties ?? {}).map((m) => text(m)), cdoc: doc(op.description, `The call ${id}.`),
                first: inline((op.description ?? `The call ${id}.`).split(/(?<=\.)\s/)[0], `The call ${id}.`) };
        }));
    const functions = c.functions.map((f) => ({ fname: text(f.name), mandatory: f.mandatory === true, since: f.since ?? 0,
        calls: [...new Set(Object.values(api.paths ?? {}).flatMap((i) => Object.values(i)).filter((op) => op?.operationId && op["x-porelo-function"] === f.name)
            .map((op) => text(op.operationId)).concat((f.calls ?? []).map(text)))] }));
    const errors = Object.entries(api.components?.schemas ?? {}).filter(([n, s]) => s["x-porelo-kind"] !== undefined &&
        !["InvalidParameter", "MethodNotFound", "StreamRequired"].includes(n)).map(([n, s]) => ({
            errorWire: text(s.properties.error.enum?.[0] ?? n), errorClass: s["x-porelo-common"] ? `${jar.package}.common.${classOf(n)}` : classOf(n) }));
    const name = c.contract;
    const files = { [`${name}Contract`]: { contract: { name, service: text(c.service), wire: text(name), major, minor, functions } } };
    if (!jar.recordsOnly && calls.length > 0) {
        files.Operation = { operations: { name, wire: text(name), calls } };
        files[`${name}Server`] = { server: { name, calls } };
        files[`${name}Routes`] = { routes: { name, calls } };
        files[`${name}Client`] = { client: { name, calls } };
        files[`${name}Errors`] = { errors: { name, list: errors } };
    }
    Object.defineProperty(files, "title", { value: `${name} ${api.info.version}`, enumerable: false });
    return files;
}
for (const { name, api } of loaded) {
    const contract = api["x-porelo-contract"].contract;
    const pkg = jar.flat ? jar.package : `${jar.package}.${contract.toLowerCase()}`;
    emit(pkg, Object.fromEntries(Object.entries(api.components?.schemas ?? {}).filter(([, s]) => !s["x-porelo-common"])),
        contractFiles(api), false);
}
if (Object.keys(common).length) emit(`${jar.package}.common`, {}, {}, true);
if (problems.length) {
    console.error([...new Set(problems)].join("\n"));
    process.exit(1);
}
