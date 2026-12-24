// Holds each contract's version to what changed since its baselines: check-versions.mjs [--write] [<root>]
// A baseline is the contract's 3.1 file at one version, baselines/<contract>/<MAJOR.MINOR>.json. What breaks a caller
// or a server asks for a new major, an addition for a new minor at least, changed words for neither. --write makes the
// baseline of a version that has none, never over one that stands. Exits 1 with one line for each finding.
import { copyFileSync, existsSync, mkdirSync, readFileSync, readdirSync } from "node:fs";
import { dirname, join } from "node:path";
import { fileURLToPath } from "node:url";
import { isDeepStrictEqual } from "node:util";

const options = process.argv.slice(2);
const write = options[0] === "--write" && options.shift() !== undefined;
if (options.length > 1 || options[0]?.startsWith("-")) {
    console.error("usage: check-versions.mjs [--write] [<root>]");
    process.exit(2);
}
const root = options[0] ?? join(dirname(fileURLToPath(import.meta.url)), "..");

const MAJOR = "major";
const MINOR = "minor";
const SCHEMAS = "#/components/schemas/";
/** Words for a person, and x-mcp, which only porelo-mcp reads: no caller and no server is held to them. */
const WORDS = new Set(["description", "summary", "title", "tags", "examples", "example", "x-mcp"]);
/** What a call says of itself for whoever grants it: its access, and the right it needs. */
const CALL_MARKS = ["x-mcp-access", "x-needs-right"];
/** What closes a call to tasks, with the reason in words. */
const CLOSED = "x-porelo-task";
/** A bound, and whether a greater value takes more. */
const BOUNDS = { minimum: false, minLength: false, minItems: false, minProperties: false,
    maximum: true, maxLength: true, maxItems: true, maxProperties: true };

const readJson = (file) => JSON.parse(readFileSync(file, "utf8"));
const isObject = (value) => value !== null && typeof value === "object" && !Array.isArray(value);
const without = (value, names) => Object.fromEntries(Object.entries(value ?? {}).filter(([name]) => !names.has(name)));
const union = (one, other) => [...new Set([...one, ...other])];
const resolve = (document, value) =>
    value?.$ref ? value.$ref.slice(2).split("/").reduce((at, name) => at?.[name], document) : value;

/** Which side writes each schema: `request` a caller, `answer` the server. */
function sides(document) {
    const reached = { request: new Set(), answer: new Set() };
    const walk = (value, side) => {
        if (Array.isArray(value)) return value.forEach((each) => walk(each, side));
        if (!isObject(value)) return;
        if (typeof value.$ref === "string") {
            const name = value.$ref;
            if (reached[side].has(name)) return;
            reached[side].add(name);
            walk(resolve(document, value), side);
        }
        Object.values(value).forEach((each) => walk(each, side));
    };
    const paths = Object.values(document.paths ?? {});
    for (const operation of paths.flatMap((item) => Object.values(item)).filter(isObject)) {
        walk([operation.parameters, operation.requestBody], "request");
        walk(operation.responses, "answer");
    }
    return (name) => {
        const [request, answer] = [reached.request.has(SCHEMAS + name), reached.answer.has(SCHEMAS + name)];
        // Documents of a command line are written by either side.
        if (paths.length === 0) return { request: true, answer: true };
        // What no call names is a stream's event, which the 3.1 file cannot tie to its call.
        return request || answer ? { request, answer } : { request: false, answer: true };
    };
}

/** Every change from one 3.1 file to another, as {place, what, number}. */
function compare(before, after) {
    const found = [];
    const tell = (place, what, number) => found.push({ place, what, number });
    /** A change that takes more, or gives more: which side is hurt by it. */
    const wider = (side) => (side.answer ? MAJOR : MINOR);
    const narrower = (side) => (side.request ? MAJOR : MINOR);

    /** Two maps by name: what is gone, what is new, and each that stands in both. */
    const each = (old, now, { gone, added, both }) => {
        for (const name of union(Object.keys(old ?? {}), Object.keys(now ?? {}))) {
            if (!Object.hasOwn(now ?? {}, name)) gone(name, old[name]);
            else if (!Object.hasOwn(old ?? {}, name)) added(name, now[name]);
            else both(name, old[name], now[name]);
        }
    };
    /** What no rule above took: it is refused, so that a new mark is never passed over. */
    const rest = (place, old, now, handled) => {
        const skip = new Set([...WORDS, ...handled]);
        each(without(old, skip), without(now, skip), {
            gone: (name) => tell(place, `${name} is removed`, MAJOR),
            added: (name) => tell(place, `${name} is new`, MAJOR),
            both: (name, one, other) => isDeepStrictEqual(one, other) || tell(place, `${name} is changed`, MAJOR),
        });
    };

    const words = (place, old, now, side, kind) => {
        const gone = old.filter((word) => !now.includes(word));
        const added = now.filter((word) => !old.includes(word));
        if (gone.length) tell(place, `${kind} loses ${gone.join(", ")}`, narrower(side));
        // Whoever reads an open list passes over a word it does not know.
        if (added.length) tell(place, `${kind} gains ${added.join(", ")}`, kind === "the open list" ? MINOR : wider(side));
    };

    /** Takes "or null" off a schema. */
    const strip = (value) => {
        const isNull = (one) => one.type === "null";
        if (!value.anyOf?.some(isNull)) return { schema: value, nullable: false };
        const others = value.anyOf.filter((one) => !isNull(one));
        const { anyOf, ...outer } = value;
        return { schema: others.length === 1 ? { ...others[0], ...outer } : { ...outer, anyOf: others }, nullable: true };
    };
    const form = (value) =>
        value.$ref?.replace(SCHEMAS, "") ?? (value.anyOf ? "a choice" : value.enum ? "a closed list" : value["x-porelo-words"] ? "an open list" : (value.type ?? "anything"));
    const key = (value) => value.$ref ?? JSON.stringify(value);

    function schema(place, first, second, side) {
        const [old, now] = [strip(first), strip(second)];
        if (!old.nullable && now.nullable) tell(place, "may now be null", wider(side));
        if (old.nullable && !now.nullable) tell(place, "may no longer be null", narrower(side));
        value(place, old.schema, now.schema, side);
    }
    function value(place, old, now, side) {
        // On the wire it stays the same text, and a reader passes over a word it does not know.
        const plain = (one, more = []) => isDeepStrictEqual(without(one, new Set([...WORDS, ...more])), { type: "string" });
        const named = resolve(after, now);
        if (plain(old) && named["x-porelo-words"] && plain(named, ["x-porelo-words"])) {
            tell(place, "the text names its words", MINOR);
            return;
        }
        if (form(old) !== form(now)) {
            tell(place, `the type changes from ${form(old)} to ${form(now)}`, MAJOR);
            return;
        }
        if (old.anyOf) {
            const [olds, nows] = [old.anyOf.map(key), now.anyOf.map(key)];
            if (olds.some((one) => !nows.includes(one))) tell(place, "a choice is removed", narrower(side));
            if (nows.some((one) => !olds.includes(one))) tell(place, "a choice is new", wider(side));
        }
        if (old.enum) words(place, old.enum, now.enum, side, "the closed list");
        if (old["x-porelo-words"]) words(place, old["x-porelo-words"], now["x-porelo-words"], side, "the open list");
        for (const [bound, greaterTakesMore] of Object.entries(BOUNDS)) {
            const [one, other] = [old[bound], now[bound]];
            if (one === other) continue;
            const more = other === undefined || (one !== undefined && other > one === greaterTakesMore);
            tell(place, `${bound} changes from ${one ?? "none"} to ${other ?? "none"}`, more ? wider(side) : narrower(side));
        }
        properties(place, old, now, side);
        // A server that offers every function takes the member as before; a mark changed or gone is told by `rest`.
        const newMark = old["x-porelo-function"] === undefined && now["x-porelo-function"] !== undefined;
        if (newMark) tell(place, `the function ${now["x-porelo-function"]} is named`, MINOR);
        const handled = [...(newMark ? ["x-porelo-function"] : []), "anyOf", "enum", "x-porelo-words", "properties", "required", ...Object.keys(BOUNDS)];
        for (const [name, mark] of [["items", "[]"], ["additionalProperties", "{}"]]) {
            if (!isObject(old[name]) || !isObject(now[name])) continue;
            schema(place + mark, old[name], now[name], side);
            handled.push(name);
        }
        rest(place, old, now, handled);
    }
    function properties(place, old, now, side) {
        const needs = (one, name) => one.required?.includes(name) ?? false;
        // A record's constructor takes its members in this order: two texts that change places still compile.
        const kept = (one, other) => Object.keys(one ?? {}).filter((name) => Object.hasOwn(other ?? {}, name)).join();
        if (kept(old.properties, now.properties) !== kept(now.properties, old.properties)) {
            tell(place, "the members change their order", MAJOR);
        }
        each(old.properties, now.properties, {
            gone: (name) => tell(`${place}.${name}`, "the member is removed", MAJOR),
            added: (name) =>
                needs(now, name) && side.request
                    ? tell(`${place}.${name}`, "a new member that a request must carry", MAJOR)
                    : tell(`${place}.${name}`, "a new member", MINOR),
            both: (name, one, other) => {
                if (!needs(old, name) && needs(now, name)) tell(`${place}.${name}`, "the member is now required", narrower(side));
                if (needs(old, name) && !needs(now, name)) tell(`${place}.${name}`, "the member is now optional", wider(side));
                schema(`${place}.${name}`, one, other, side);
            },
        });
    }

    const REQUEST = { request: true, answer: false };
    const ANSWER = { request: false, answer: true };
    function content(place, old, now, side) {
        each(old, now, {
            gone: (type) => tell(place, `${type} is removed`, MAJOR),
            added: (type) => tell(place, `${type} is new`, MINOR),
            both: (type, one, other) => {
                if (side.answer && place.match(/ [45]\d\d$/)) errors(place, one.schema, other.schema);
                else schema(place, one.schema ?? {}, other.schema ?? {}, side);
                rest(place, one, other, ["schema"]);
            },
        });
    }
    /** What a call may answer with one status, one error or several. */
    function errors(place, old, now) {
        const names = (one) => (one?.anyOf ?? (one ? [one] : [])).map(key);
        const [olds, nows] = [names(old), names(now)];
        const plain = (one) => one.replace(SCHEMAS, "");
        for (const one of olds) if (!nows.includes(one)) tell(place, `the error ${plain(one)} is removed`, MAJOR);
        for (const one of nows) if (!olds.includes(one)) tell(place, `a new error ${plain(one)}`, MINOR);
    }
    function parameters(place, old, now) {
        const named = (document, list) =>
            Object.fromEntries((list ?? []).map((one) => resolve(document, one)).map((one) => [`${one.in} ${one.name}`, one]));
        each(named(before, old), named(after, now), {
            gone: (_, one) => tell(`${place} ${one.name}`, "the parameter is removed", MAJOR),
            added: (_, one) => tell(`${place} ${one.name}`, one.required ? "a new required parameter" : "a new parameter", one.required ? MAJOR : MINOR),
            both: (_, one, other) => {
                if (!one.required && other.required) tell(`${place} ${one.name}`, "the parameter is now required", MAJOR);
                if (one.required && !other.required) tell(`${place} ${one.name}`, "the parameter is now optional", MINOR);
                schema(`${place} ${one.name}`, one.schema, other.schema, REQUEST);
                rest(`${place} ${one.name}`, one, other, ["required", "schema"]);
            },
        });
    }
    function operation(old, now) {
        const place = old.operationId;
        if (now.operationId !== place) tell(place, `the call is renamed to ${now.operationId}`, MAJOR);
        parameters(place, old.parameters, now.parameters);
        const [one, other] = [old.requestBody, now.requestBody];
        if (one && other) {
            if (!one.required && other.required) tell(place, "the body is now required", MAJOR);
            if (one.required && !other.required) tell(place, "the body is now optional", MINOR);
            content(place, one.content, other.content, REQUEST);
            rest(place, one, other, ["required", "content"]);
        } else if (one || other) {
            tell(place, one ? "the body is removed" : "a new body", one || other.required ? MAJOR : MINOR);
        }
        each(old.responses, now.responses, {
            gone: (status) => tell(`${place} ${status}`, "the status is removed", MAJOR),
            added: (status) => tell(`${place} ${status}`, "a new status", MINOR),
            both: (status, was, is) => {
                content(`${place} ${status}`, was.content, is.content, ANSWER);
                each(was.headers, is.headers, {
                    gone: (name) => tell(`${place} ${status}`, `the header ${name} is removed`, MAJOR),
                    added: (name) => tell(`${place} ${status}`, `a new header ${name}`, MINOR),
                    both: (name, a, b) => rest(`${place} ${status} ${name}`, a, b, []),
                });
                rest(`${place} ${status}`, was, is, ["content", "headers"]);
            },
        });
        // Whoever knows no such mark goes on as before; one changed or gone is told by `rest`.
        const marks = CALL_MARKS.filter((name) => old[name] === undefined && now[name] !== undefined);
        for (const name of marks) tell(place, `${name} is named`, MINOR);
        const closed = [old, now].map((one) => String(one[CLOSED] ?? "").startsWith("false "));
        if (closed[0] !== closed[1]) tell(place, `${CLOSED} is ${closed[1] ? "named" : "taken away"}`, closed[1] ? MAJOR : MINOR);
        const known = [old, now].every((one, at) => one[CLOSED] === undefined || closed[at]) ? [CLOSED] : [];
        rest(place, old, now, ["operationId", "parameters", "requestBody", "responses", ...marks, ...known]);
    }

    each(before.paths, after.paths, {
        gone: (path) => tell(path, "the call is removed", MAJOR),
        added: (path) => tell(path, "a new call", MINOR),
        both: (path, old, now) =>
            each(old, now, {
                gone: (method) => tell(path, `${method} is removed`, MAJOR),
                added: (method) => tell(path, `${method} is new`, MINOR),
                both: (_, one, other) => operation(one, other),
            }),
    });

    const [oldSides, newSides] = [sides(before), sides(after)];
    each(before.components?.schemas, after.components?.schemas, {
        gone: (name) => tell(name, "the type is removed", MAJOR),
        added: (name) => tell(name, "a new type", MINOR),
        both: (name, old, now) => {
            const [was, is] = [oldSides(name), newSides(name)];
            schema(name, old, now, { request: was.request || is.request, answer: was.answer || is.answer });
        },
    });
    rest("components", before.components, after.components, ["schemas", "parameters"]);

    const [was, is] = [before["x-porelo-contract"] ?? {}, after["x-porelo-contract"] ?? {}];
    const functions = (one) => Object.fromEntries((one.functions ?? []).map((each) => [each.name, each]));
    each(functions(was), functions(is), {
        gone: (name) => tell(name, "the function is removed", MAJOR),
        // A server of this major that lacks a mandatory function is no longer used.
        added: (name, one) => tell(name, one.mandatory ? "a new mandatory function" : "a new function", one.mandatory ? MAJOR : MINOR),
        both: (name, one, other) => {
            if (one.mandatory !== other.mandatory) tell(name, `the function is ${other.mandatory ? "now" : "no longer"} mandatory`, MAJOR);
            const [olds, nows] = [one.calls ?? [], other.calls ?? []];
            for (const call of olds) if (!nows.includes(call)) tell(name, `the function loses the call ${call}`, MAJOR);
            for (const call of nows) if (!olds.includes(call)) tell(name, `the function gains the call ${call}`, MINOR);
            rest(name, one, other, ["mandatory", "calls"]);
        },
    });
    rest("the contract", was, is, ["functions"]);
    rest("the document", before, after, ["info", "paths", "components", "x-porelo-contract"]);
    return found;
}

const VERSION = /^(0|[1-9]\d*)\.(0|[1-9]\d*)$/;
const numbers = (version) => version.match(VERSION).slice(1).map(Number);
const order = (one, other) => {
    const [a, b] = [numbers(one), numbers(other)];
    return a[0] - b[0] || a[1] - b[1];
};

let count = 0;
const refuse = (contract, line) => {
    count += 1;
    console.error(`${contract}: ${line}`);
};
/** Tells each change between two versions that the second's number does not carry. */
const hold = (contract, before, after) => {
    const [old, now] = [before.info.version, after.info.version];
    if (numbers(old)[0] !== numbers(now)[0]) return true;
    const open = compare(before, after).filter(({ number }) => number === MAJOR || old === now);
    for (const { place, what, number } of open) refuse(contract, `${place}: ${what}: the ${number} must rise`);
    return open.length === 0;
};

const folder = join(root, "baselines");
const contracts = Object.values(readJson(join(root, "tools", "contracts.json"))).flatMap((jar) => jar.contracts);
for (const name of existsSync(folder) ? readdirSync(folder) : []) {
    if (!contracts.includes(name)) refuse(name, "baselines stand here and tools/contracts.json names no contract of this name");
}
for (const contract of contracts) {
    const file = join(root, "generated", "openapi", "3.1", `${contract}.json`);
    const now = readJson(file);
    const { version } = now.info;
    if (!VERSION.test(version)) {
        refuse(contract, `${version}: the version is not MAJOR.MINOR`);
        continue;
    }
    const own = join(folder, contract);
    const baselines = [];
    for (const name of existsSync(own) ? readdirSync(own) : []) {
        const at = name.replace(/\.json$/, "");
        const baseline = name.endsWith(".json") && VERSION.test(at) ? readJson(join(own, name)) : undefined;
        if (baseline?.info.version === at) baselines.push(baseline);
        else refuse(contract, `baselines/${contract}/${name}: ${baseline ? `holds version ${baseline.info.version}` : "is no baseline, <MAJOR.MINOR>.json"}`);
    }
    baselines.sort((one, other) => order(one.info.version, other.info.version));
    const highest = baselines.at(-1)?.info.version;
    if (highest && order(version, highest) < 0) {
        refuse(contract, `${version}: the version is lower than its baseline ${highest}`);
        continue;
    }
    let holds = true;
    // Each baseline to the next, so that writing one never lets a break through.
    for (const [index, baseline] of baselines.entries()) {
        if (index > 0) holds = hold(contract, baselines[index - 1], baseline) && holds;
    }
    if (highest) holds = hold(contract, baselines.at(-1), now) && holds;
    if (highest === version) continue;
    if (write && holds) {
        mkdirSync(own, { recursive: true });
        copyFileSync(file, join(own, `${version}.json`));
        console.log(`${contract}: baselines/${contract}/${version}.json is written`);
    } else {
        refuse(contract, `${version}: this version has no baseline of its own: node tools/check-versions.mjs --write makes it once nothing else stands here`);
    }
}
if (count > 0) process.exit(1);
console.log(`${contracts.length} contracts hold to their baselines`);
