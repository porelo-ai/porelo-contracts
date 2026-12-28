// The setup script's documents: the examples of doc/setup.md against the schemas, and the one form of a record's line.
import assert from "node:assert/strict";
import { readdirSync, readFileSync } from "node:fs";
import { test } from "node:test";

const folder = new URL("../../generated/json-schema/setup/", import.meta.url);
const read = (url) => readFileSync(url, "utf8");
const schemas = Object.fromEntries(readdirSync(folder).map((file) => [file, JSON.parse(read(new URL(file, folder)))]));
const page = read(new URL("../../doc/setup.md", import.meta.url));
const examples = [...page.matchAll(/^```json\n([^]*?)^```$/gm)].flatMap(([, block]) => block.trimEnd().split("\n"));
const lines = examples.filter((line) => "by" in JSON.parse(line));

const SAID = ["$schema", "$id", "description"];
const CHECKS = {
    $ref: (ref, value, at) => faults(schemas[ref], value, at),
    type: (type, value, at) => {
        const found = Array.isArray(value) ? "array" : value === null ? "null" : Number.isInteger(value) ? "integer" : typeof value;
        return found === type ? [] : [`${at} is no ${type}`];
    },
    properties: (members, value, at) => Object.entries(members).flatMap(([name, schema]) =>
        Object.hasOwn(value, name) ? faults(schema, value[name], `${at}.${name}`) : []),
    required: (names, value, at) => names.filter((name) => !Object.hasOwn(value, name)).map((name) => `${at}.${name} is missing`),
    items: (schema, value, at) => value.flatMap((each, index) => faults(schema, each, `${at}[${index}]`)),
    const: (only, value, at) => (value === only ? [] : [`${at} is not ${only}`]),
    enum: (words, value, at) => (words.includes(value) ? [] : [`${at} is none of ${words}`]),
    pattern: (pattern, value, at) => (new RegExp(pattern, "u").test(value) ? [] : [`${at} is not as ${pattern}`]),
    minimum: (least, value, at) => (value >= least ? [] : [`${at} is below ${least}`]),
    maximum: (most, value, at) => (value <= most ? [] : [`${at} is above ${most}`]),
};

/** What is wrong with a value; a keyword no check here knows is refused, never passed over. */
function faults(schema, value, at = "") {
    assert.ok(schema, `no schema for ${at}`);
    const { type, ...rest } = schema;
    const wrong = type === undefined ? [] : CHECKS.type(type, value, at);
    if (wrong.length > 0) return wrong;
    return Object.entries(rest).filter(([word]) => !SAID.includes(word)).flatMap(([word, says]) => {
        assert.ok(CHECKS[word], `the keyword ${word} at ${at || "the top"} has no check`);
        return CHECKS[word](says, value, at);
    });
}

const kinds = Object.fromEntries(Object.entries(schemas).filter(([file]) => file.startsWith("Added"))
    .map(([file, schema]) => [schema.properties.kind.const, file]));

/** Whether a line has the record's one form: the members of its kind, all and in their order, written as compact JSON. */
function sound(line) {
    let said;
    try {
        said = JSON.parse(line);
    } catch {
        return false;
    }
    const schema = schemas[kinds[said?.kind]];
    if (!schema || faults(schema, said).length > 0) return false;
    return JSON.stringify(Object.fromEntries(Object.keys(schema.properties).map((name) => [name, said[name]]))) === line;
}

const answer = (member) => JSON.parse(examples.find((line) => member in JSON.parse(line)));

test("the page's answers are as their schemas say", () => {
    assert.deepEqual(faults(schemas["SetUpAnswer.json"], answer("parts")), []);
    assert.deepEqual(faults(schemas["InspectAnswer.json"], answer("system")), []);
    assert.deepEqual(faults(schemas["TakeOffAnswer.json"], answer("blocks")), []);
    assert.equal(examples.length, lines.length + 3);
});

// Harm: a list left out is read as nothing that blocks.
test("an answer without one of its lists, or of another form's version, is refused", () => {
    for (const list of ["blocks", "lost", "goes", "stays", "undo"]) {
        const { [list]: _, ...without } = answer("blocks");
        assert.deepEqual(faults(schemas["TakeOffAnswer.json"], without), [`.${list} is missing`]);
    }
    assert.deepEqual(faults(schemas["TakeOffAnswer.json"], { ...answer("blocks"), v: 2 }), [".v is above 1"]);
});

// Harm: the script, which has no JSON parser, cannot join the answer of a part, and Porelo cannot be taken off.
test("the page's answer before taking off is in the form the script joins", () => {
    const text = examples.find((line) => "blocks" in JSON.parse(line));
    const order = (file, value) => Object.fromEntries(Object.keys(schemas[file].properties)
        .filter((name) => Object.hasOwn(value, name)).map((name) => [name, value[name]]));
    const { v, blocks, lost, goes, stays, undo } = JSON.parse(text);
    const each = (file, entries) => entries.map((entry) => order(file, entry));
    assert.equal(JSON.stringify({ v, blocks: each("Blocking.json", blocks), lost: each("Losing.json", lost),
        goes: each("Going.json", goes), stays: each("Staying.json", stays), undo }), text);
    const plain = new RegExp(schemas["PlainText.json"].pattern, "u");
    const texts = [blocks, lost, goes, stays].flat().flatMap(Object.values).filter((value) => typeof value === "string");
    assert.deepEqual(texts.filter((value) => !plain.test(value)), []);
});

test("an answer takes a kind not known", () => {
    const later = { ...answer("blocks"), blocks: [{ kind: "later", account: "anna" }] };
    assert.deepEqual(faults(schemas["TakeOffAnswer.json"], later), []);
});

test("the page shows a line of every kind, each in the record's form", () => {
    assert.deepEqual(new Set(lines.map((line) => JSON.parse(line).kind)), new Set(Object.keys(kinds)));
    assert.deepEqual(lines.filter((line) => !sound(line)), []);
});

// Harm: the script, which has no JSON parser, reads another thing from a line than was written, and takes that off.
for (const [what, change] of Object.entries({
    "a space": (line) => line.replace(',"kind"', ', "kind"'),
    "another order": (line) => line.replace(/"v":1,("by":"[^"]*"),/, '$1,"v":1,'),
    "a quote in a value": (line) => line.replace(/("(?:name|path|account|group)":"[^"]*)"/, '$1\\""'),
    "a member more": (line) => line.replace(/}$/, ',"more":1}'),
    "a member less": (line) => line.replace(/,"[a-z]+":[^,]*}$/, "}"),
    "a writer not known": (line) => line.replace(/"by":"[^"]*"/, '"by":"another"'),
    "a kind not known": (line) => line.replace(/"kind":"[^"]*"/, '"kind":"another"'),
    "an empty text": (line) => line.replace(/("(?:name|path|account|group)"):"[^"]*"/, '$1:""'),
    "a letter written as an escape": (line) => line.replace(/("(?:name|path|account|group)"):"./, '$1:"\\u0061'),
    "a line feed in it": (line) => `${line}\n`,
})) {
    test(`a line with ${what} is refused`, () => {
        for (const line of lines) {
            const changed = change(line);
            assert.notEqual(changed, line);
            assert.equal(sound(changed), false, changed);
        }
    });
}

test("a number is written in one way", () => {
    const line = lines.find((each) => each.includes('"from":231072'));
    for (const number of ["0231072", "231072.0", "2.31072e5", "-1", "0", '"231072"']) {
        assert.equal(sound(line.replace("231072", number)), false, number);
    }
});
