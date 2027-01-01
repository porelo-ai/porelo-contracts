// Writes the Dart of one package from the OpenAPI 3.1 files of its contracts:
//   node generate-dart.mjs <the package's lib folder> <file.json>...
// One library per contract, common.dart for the models of spec/common. What it does not know it refuses.
import { readdirSync, readFileSync, rmSync, writeFileSync, mkdirSync } from "node:fs";
import { join } from "node:path";

const WIDTH = 120;
const PROBLEM = "application/problem+json";
const JSON_TYPE = "application/json";
const BYTES = "application/octet-stream";
const METHODS = ["get", "post", "put", "patch", "delete"];

// Words no identifier may be, and the members every Dart object or generated model already has.
const RESERVED = new Set(
    ("assert await break case catch class const continue default do else enum extends false final finally for if in is " +
        "new null rethrow return super switch this throw true try var void when while with yield " +
        "hashCode runtimeType toString noSuchMethod toJson fromJson").split(" "),
);

// The names the generated code itself uses, which no model may take.
const TAKEN = new Set(
    ("bool double int num String Object List Map Future Stream MapEntry Uint8List Members Reader Given Tagged Caller " +
        "PlannerCaller PlannerRefusal Transport WireRequest WireResponse ContractCall ContractError ListedError " +
        "Streams NoAnswer BrokenAnswer").split(" "),
);

function fail(place, words) {
    throw new Error(`${place}: ${words}`);
}

const upper = (text) => text.charAt(0).toUpperCase() + text.slice(1);
const lower = (text) => text.charAt(0).toLowerCase() + text.slice(1);
const quoted = (text) => `'${text.replace(/[\\$']/g, "\\$&").replace(/\n/g, "\\n")}'`;
const snake = (name) => name.replace(/([a-z0-9])([A-Z])/g, "$1_$2").toLowerCase();
const same = (a, b) => JSON.stringify(a) === JSON.stringify(b);

/** A name as Dart takes it, from one that may hold anything. */
function camel(text, place) {
    const parts = text.split(/[^A-Za-z0-9]+/).filter((part) => part !== "");
    if (parts.length === 0) fail(place, "a name without a letter or digit");
    const words = parts.map((part) => (/^[A-Z][A-Z0-9]+$/.test(part) ? part.toLowerCase() : part));
    const name = lower(words[0]) + words.slice(1).map(upper).join("");
    return /^[0-9]/.test(name) ? `n${name}` : name;
}

/** A member's name: as on the wire, where Dart takes it. */
function member(name, place) {
    const dart = /^[A-Za-z][A-Za-z0-9_]*$/.test(name) ? name : camel(name, place);
    return RESERVED.has(dart) ? `${dart}_` : dart;
}

function word(name, place) {
    const dart = camel(name, place);
    return RESERVED.has(dart) ? `${dart}_` : dart;
}

/** The lines of a description as a doc comment, its paragraphs and lists kept, its lines laid anew. */
function doc(text, indent = "") {
    if (!text) return "";
    const lines = [];
    let line = "";
    const flush = () => {
        if (line !== "") lines.push(line);
        line = "";
    };
    const most = WIDTH - indent.length - 4;
    for (const raw of text.trim().split("\n")) {
        const words = raw.trim().split(/\s+/).filter((each) => each !== "");
        if (words.length === 0) {
            flush();
            if (lines.at(-1) !== "") lines.push("");
            continue;
        }
        if (/^([-*|]|\d+\.)$/.test(words[0])) flush();
        for (const each of words) {
            if (line !== "" && line.length + 1 + each.length > most) flush();
            line = line === "" ? each : `${line} ${each}`;
        }
    }
    flush();
    return lines.map((each) => `${indent}///${each === "" ? "" : ` ${each}`}\n`).join("");
}

/** The models of one library, collected from the schemas of its contracts. */
class Library {
    constructor() {
        this.models = new Map();
        this.words = new Map();
        this.unions = new Map();
    }

    names() {
        return [...this.models.keys(), ...this.words.keys(), ...this.unions.keys()];
    }
}

/** Reads the schemas of one contract's file. */
class Contract {
    constructor(file, common) {
        this.file = file;
        this.document = JSON.parse(readFileSync(file, "utf8"));
        const about = this.document["x-porelo-contract"] ?? fail(file, "no x-porelo-contract");
        this.name = about.contract;
        this.planner = this.name === "Planner";
        const version = /^(\d+)\.(\d+)(\.\d+)?$/.exec(this.document.info.version) ?? fail(file, "no version as 1.0");
        [this.major, this.minor] = [version[1], version[2]];
        this.schemas = this.document.components?.schemas ?? {};
        this.own = new Library();
        this.common = common;
        /** The names of common.dart this contract reaches. */
        this.reached = new Set();
        this.errors = new Map();
        this.calls = [];
    }

    schema(ref) {
        const name = ref.replace("#/components/schemas/", "");
        return [name, this.schemas[name] ?? fail(this.file, `no schema ${ref}`)];
    }

    /** Where a schema's Dart goes, and its name there. */
    home(name) {
        if (!/^[A-Za-z][A-Za-z0-9]*$/.test(name)) fail(this.file, `the schema's name ${name} is none of Dart`);
        return [this.schemas[name]?.["x-porelo-common"] ? this.common : this.own, upper(name)];
    }

    add(kind, library, name, content, place) {
        if (TAKEN.has(name)) fail(place, `the name ${name} is taken`);
        for (const other of ["models", "words", "unions"]) {
            if (other !== kind && library[other].has(name)) fail(place, `the name ${name} is met twice`);
        }
        const held = library[kind].get(name);
        if (held !== undefined && !same(held, content)) fail(place, `${name} is met twice with different contents`);
        library[kind].set(name, content);
        if (library === this.common) this.reached.add(name);
    }

    /**
     * What a schema is in Dart: `kind`, whether it may be null, what it holds, and the class of its known words.
     * `owner` names a class made for what has no name of its own.
     */
    type(schema, place, library, owner) {
        if (schema.$ref) {
            const [name, target] = this.schema(schema.$ref);
            const [home, dart] = this.home(name);
            if (this.isModel(target)) {
                this.model(name, target);
                return { kind: "model", name: dart, leaveOut: this.leavesOut(target) };
            }
            return this.type(target, name, home, dart);
        }
        const either = schema.anyOf ?? schema.oneOf;
        if (either) return this.either(either, place, library, owner);
        if (schema.allOf) {
            if (schema.allOf.length !== 1) fail(place, "an allOf of more than one that is no model of its own");
            return this.type(schema.allOf[0], place, library, owner);
        }
        if (Array.isArray(schema.type)) {
            const types = schema.type.filter((each) => each !== "null");
            if (types.length !== 1) fail(place, "more than one type");
            return { ...this.type({ ...schema, type: types[0] }, place, library, owner), nullable: true };
        }
        const words = schema["x-porelo-words"] ?? schema.enum ?? (schema.const === undefined ? undefined : [schema.const]);
        if (words) {
            if (!words.every((each) => typeof each === "string")) fail(place, "a word that is no text");
            this.add("words", library, owner, [...words], place);
            return { kind: "text", words: owner };
        }
        switch (schema.type) {
            case "string":
                return { kind: "text" };
            case "boolean":
                return { kind: "flag" };
            case "integer":
                return { kind: "whole" };
            case "number":
                return { kind: "fraction" };
            case "array":
                return { kind: "list", of: this.type(schema.items ?? {}, `${place}[]`, library, owner) };
            case "object":
                if (schema.properties && Object.keys(schema.properties).length > 0) {
                    this.members(library, owner, schema, place);
                    return { kind: "model", name: owner, leaveOut: this.leavesOut(schema) };
                }
                if (typeof schema.additionalProperties !== "object") return { kind: "object" };
                if (Object.keys(schema.additionalProperties).length === 0) return { kind: "object" };
                return { kind: "map", of: this.type(schema.additionalProperties, `${place}{}`, library, owner) };
            case undefined:
                if (Object.keys(schema).every((key) => key === "description" || key.startsWith("x-"))) {
                    return { kind: "any" };
                }
        }
        return fail(place, `a schema of keys ${Object.keys(schema)}, which has no form in Dart`);
    }

    either(either, place, library, owner) {
        const some = either.filter((each) => each.type !== "null");
        if (some.length === 0) fail(place, "nothing but null");
        const nullable = some.length < either.length;
        if (some.length === 1) return { ...this.type(some[0], place, library, owner), ...(nullable && { nullable }) };
        const types = some.map((each, at) => this.type(each, place, library, `${owner}${at + 1}`));
        if (types.every((each) => each.kind === "text")) return { kind: "text", ...(nullable && { nullable }) };
        if (types.every((each) => each.kind === "model" && !each.nullable)) {
            this.add("unions", library, owner, types.map((each) => each.name), place);
            return { kind: "union", name: owner, ...(nullable && { nullable }) };
        }
        return fail(place, "a choice between forms, which has none in Dart");
    }

    leavesOut(schema) {
        const mark = schema["x-porelo-unreadable"];
        if (mark !== undefined && mark !== "leave-out") fail(this.file, `x-porelo-unreadable is ${mark}`);
        return mark !== undefined;
    }

    isModel(schema) {
        if (schema.allOf) return schema.allOf.length > 1 || schema.properties !== undefined;
        return schema.type === "object" && schema.additionalProperties === undefined;
    }

    /** The members of a model with those of what it extends, in their order. */
    whole(schema, place) {
        const properties = {};
        const required = new Set();
        for (const part of schema.allOf ?? []) {
            const above = this.whole(part.$ref ? this.schema(part.$ref)[1] : part, place);
            Object.assign(properties, above.properties);
            above.required.forEach((each) => required.add(each));
        }
        Object.assign(properties, schema.properties ?? {});
        (schema.required ?? []).forEach((each) => required.add(each));
        return { properties, required };
    }

    model(name, schema) {
        const [library, dart] = this.home(name);
        if (library === this.common) this.reached.add(dart);
        const known = library.models.get(dart);
        if (known?.reading === this) return;
        this.members(library, dart, schema, name);
    }

    members(library, dart, schema, place) {
        const more = schema.additionalProperties;
        if (more && !(more.not && Object.keys(more.not).length === 0)) fail(place, "members beside free ones");
        const held = library.models.get(dart);
        // Set before its members are read, since a model may hold itself.
        library.models.set(dart, { reading: this });
        const { properties, required } = this.whole(schema, place);
        const names = new Set();
        const members = Object.entries(properties).map(([wire, property]) => {
            const at = `${place}.${wire}`;
            const name = member(wire, at);
            if (names.has(name)) fail(at, `two members named ${name} in Dart`);
            names.add(name);
            const told = this.type(property, at, library, dart + upper(camel(wire, at)));
            // Null that means left out needs no form of its own: the reader takes it as absent.
            const type = property["x-porelo-null"] === "left-out" ? { ...told, nullable: false } : told;
            const leaveOut = this.leavesOut(property) || type.leaveOut === true;
            const absence = property["x-porelo-absent"];
            const filled = absence !== undefined;
            if (filled && (absence !== "default" || required.has(wire) || type.kind !== "flag" || type.nullable || leaveOut || typeof property.default !== "boolean")) {
                fail(at, `x-porelo-absent is ${absence}, for an optional member that is true or false and has a default`);
            }
            const form = filled ? "filled" : leaveOut && !(required.has(wire) && type.kind === "list")
                ? "readable"
                : required.has(wire)
                  ? type.nullable
                      ? "nullable"
                      : "required"
                  : type.nullable
                    ? "given"
                    : "optional";
            const wanted = property["x-porelo-function"];
            return { wire, name, type, form, leaveOut, ...(filled && { fallback: property.default }), description: property.description, ...(wanted && { wanted }) };
        });
        if (names.has("functions") && members.some((each) => each.wanted)) fail(place, "a member functions beside marked ones");
        library.models.delete(dart);
        const content = { description: schema.description, members };
        if (held !== undefined && held.reading === undefined && !same(strip(held), content)) {
            fail(place, `${dart} is met twice with different contents`);
        }
        this.add("models", library, dart, held?.reading === undefined && held ? held : content, place);
        Object.defineProperty(library.models.get(dart), "reading", { value: this, enumerable: false, writable: true });
    }

    read() {
        for (const [path, item] of Object.entries(this.document.paths)) {
            for (const method of METHODS.filter((each) => item[each])) this.call(path, method, item[method], item);
        }
        // A model no call reaches is the contract's too, as an event of a stream the caller reads itself.
        for (const [name, schema] of Object.entries(this.schemas)) {
            if (schema["x-porelo-kind"] || this.isEvents(name)) continue;
            if (this.isModel(schema)) this.model(name, schema);
            else this.type(schema, name, ...this.home(name));
        }
        return this;
    }

    isEvents(name) {
        const [, dart] = this.home(name);
        return this.calls.some((call) => call.streams !== "once" && dart === `${upper(call.name)}Events`);
    }

    call(path, method, operation, item) {
        // The daemon's description of all its contracts, which is no call of one of them.
        if (!this.planner && path === "/openapi") return;
        const name = operation.operationId ?? fail(path, "no operationId");
        const place = `${this.name}.${name}`;
        // The planner's streams carry events of their own, which their reader reads itself.
        const own = this.planner && operation.responses["200"]?.content?.["text/event-stream"] !== undefined;
        const streams = operation["x-porelo-stream"] ?? (own ? "only" : "once");
        if (!["once", "asked", "only"].includes(streams)) fail(place, `x-porelo-stream is ${streams}`);
        const call = { name, path, method: method.toUpperCase(), streams, description: operation.description, place };
        call.parameters = [...(item.parameters ?? []), ...(operation.parameters ?? [])].map((each) =>
            each.$ref ? this.document.components.parameters[each.$ref.split("/").at(-1)] : each,
        );
        const body = operation.requestBody?.content?.[JSON_TYPE]?.schema;
        const sent = operation.requestBody?.content ?? {};
        if (this.planner && this.isFile(sent[BYTES]) && Object.keys(sent).length === 1) {
            if (operation.requestBody.required !== true) fail(place, "a file that may be left out");
            call.file = true;
        } else if (operation.requestBody && !body) {
            fail(place, "a body that is no JSON");
        }
        if (body) {
            call.request = this.type(body, place, this.own, `${upper(name)}Request`);
            call.bodyRequired = operation.requestBody.required === true;
        }
        for (const [status, sent] of Object.entries(operation.responses)) {
            const answer = sent.$ref ? this.document.components.responses[sent.$ref.split("/").at(-1)] : sent;
            if (status.startsWith("2")) this.answer(call, answer, status);
            else if (status === "304") call.tagged = true;
            else this.listErrors(answer, status, place);
        }
        if (!this.planner && (path !== `/${this.name}/${name}` || method !== "post" || call.parameters.length > 0)) {
            fail(place, `is no POST on /${this.name}/${name} with a body alone`);
        }
        if (!this.planner && !call.request) fail(place, "no request");
        this.calls.push(call);
    }

    answer(call, answer, status) {
        if (call.answer) fail(call.place, "more than one success");
        const content = answer.content ?? {};
        const named = `${upper(call.name)}Answer`;
        if (content[JSON_TYPE]) {
            call.answer = this.type(content[JSON_TYPE].schema, call.place, this.own, named);
        } else if (content[BYTES]) {
            call.answer = { kind: "bytes" };
        } else if (this.planner && this.isFile(content["*/*"]) && Object.keys(content).length === 1) {
            call.answer = { kind: "file" };
        } else if (call.streams === "only" && !this.planner) {
            call.answer = this.type({ $ref: `#/components/schemas/${named}` }, call.place, this.own, named);
        } else if (call.streams === "only") {
            call.answer = { kind: "events" };
        } else if (Object.keys(content).length > 0) {
            fail(call.place, `an answer of ${Object.keys(content)}`);
        } else if (this.planner) {
            if (status !== "204") fail(call.place, `an answer ${status} without a body`);
            call.answer = { kind: "nothing" };
        } else {
            // TypeSpec writes no body for an answer without a member; on the wire it is `{}` as every other's.
            this.add("models", this.own, named, { members: [] }, call.place);
            call.answer = { kind: "model", name: named };
        }
    }

    /** Whether a content is a file's bytes: a text of the format binary. */
    isFile(content) {
        const schema = content?.schema?.$ref ? this.schema(content.schema.$ref)[1] : content?.schema;
        return schema?.type === "string" && schema.format === "binary";
    }

    listErrors(answer, status, place) {
        const content = answer.content ?? {};
        const schema = content[JSON_TYPE]?.schema ?? content[PROBLEM]?.schema;
        if (!schema) return;
        for (const each of schema.anyOf ?? schema.oneOf ?? [schema]) {
            if (!each.$ref) fail(place, `an error ${status} without a name`);
            const [name, error] = this.schema(each.$ref);
            if (this.planner) {
                this.planned(name, error, status);
                continue;
            }
            const words = error.properties?.error?.enum;
            if (words?.length !== 1 || !error["x-porelo-kind"]) fail(place, `${name} is no error of the contract's form`);
            this.error(words[0], status, place);
        }
    }

    /** The planner's refusals, where its file names them. */
    planned() {}

    error(name, status, place) {
        const held = this.errors.get(name);
        if (held !== undefined && held !== status) fail(place, `the error ${name} has two statuses`);
        this.errors.set(name, status);
    }
}

const strip = ({ description, members }) => ({ description, members });

const SCALARS = {
    text: ["String", "Members.text"],
    flag: ["bool", "Members.flag"],
    whole: ["int", "Members.whole"],
    fraction: ["double", "Members.fraction"],
    any: ["Object?", "Members.any"],
    object: ["Map<String, Object?>", "Members.object"],
};

/** The Dart type, without the mark of null. */
function bare(type) {
    if (SCALARS[type.kind]) return SCALARS[type.kind][0];
    if (type.kind === "list") return `List<${dartType(type.of)}>`;
    if (type.kind === "map") return `Map<String, ${dartType(type.of)}>`;
    return type.name;
}

const orNull = (dart) => (dart.endsWith("?") ? dart : `${dart}?`);
const dartType = (type) => (type.nullable ? orNull(bare(type)) : bare(type));

/** What reads a value that is not null. */
function reader(type, leaveOut = false) {
    if (SCALARS[type.kind]) return SCALARS[type.kind][1];
    if (type.kind === "union") fail(type.name, "a choice between models is written, never read");
    if (type.kind === "model") return `${type.name}.fromJson`;
    const entry = type.of.nullable ? `Members.orNull(${reader(type.of)})` : reader(type.of);
    if (type.kind === "map") return `Members.mapOf(${entry})`;
    return `Members.${leaveOut || type.of.leaveOut ? "readableListOf" : "listOf"}(${entry})`;
}

const isPlain = (type) => SCALARS[type.kind] !== undefined || (type.of !== undefined && isPlain(type.of));

/** What writes `value`, of `type`; `depth` keeps the names of nested loops apart. */
function written(type, value, depth = 1) {
    if (isPlain(type)) return value;
    if (type.kind === "model" || type.kind === "union") return `${value}${type.nullable ? "?" : ""}.toJson()`;
    if (type.nullable) {
        const inner = written({ ...type, nullable: false }, `v${depth}`, depth + 1);
        return `switch (${value}) { null => null, final v${depth} => ${inner} }`;
    }
    const each = `e${depth}`;
    if (type.kind === "list") return `[for (final ${each} in ${value}) ${written(type.of, each, depth + 1)}]`;
    return `{for (final ${each} in ${value}.entries) ${each}.key: ${written(type.of, `${each}.value`, depth + 1)}}`;
}

function memberType({ form, type }) {
    if (form === "given") return `Given<${bare(type)}>?`;
    if (form === "required" || form === "filled") return dartType(type);
    return orNull(bare(type));
}

function memberWritten({ form, type, name, wire }) {
    const key = quoted(wire);
    if (form === "required" || form === "nullable" || form === "filled") {
        return `${key}: ${written({ ...type, nullable: form === "nullable" }, name)},`;
    }
    if (form === "given") return `if (${name} case final v1?) ${key}: ${written({ ...type, nullable: true }, "v1.value", 2)},`;
    if (isPlain(type)) return `${key}: ?${name},`;
    if (type.kind === "model" || type.kind === "union") return `${key}: ?${name}?.toJson(),`;
    return `if (${name} case final v1?) ${key}: ${written({ ...type, nullable: false }, "v1", 2)},`;
}

function words(type) {
    if (type.words) return type.words;
    return type.of ? words(type.of) : undefined;
}

function modelText(name, { description, members }, implemented) {
    const base = implemented.length > 0 ? ` implements ${implemented.join(", ")}` : "";
    const parameters = members.map(({ form, name: each, fallback }) =>
        form === "required" || form === "nullable" ? `required this.${each}` : form === "filled" ? `this.${each} = ${fallback}` : `this.${each}`,
    );
    const reads = members.map(
        ({ form, name: each, wire, type, leaveOut, fallback }) => form === "filled"
            ? `${each}: members.optional(${quoted(wire)}, ${reader(type)}) ?? ${fallback},`
            : `${each}: members.${form}(${quoted(wire)}, ${reader(type, leaveOut)}),`,
    );
    const fields = members.map((each) => {
        const known = words(each.type);
        const told = known ? `One of [${known}], or a word this code does not know.` : "";
        const text = [each.description, told].filter((part) => part).join("\n\n");
        return `${doc(text, "  ")}  final ${memberType(each)} ${each.name};\n`;
    });
    const marked = members.filter((each) => each.wanted).map((each) => `${quoted(each.wire)}: ${quoted(each.wanted)},\n`);
    const functions = marked.length > 0
        ? `  /// The function each member belongs to, by its name on the wire; one not here belongs to the contract's own.\n` +
          `  static const functions = {\n${marked.join("")}};\n\n`
        : "";
    const over = implemented.length > 0 ? "@override\n" : "";
    return `${doc(description)}final class ${name}${base} {
  const ${name}(${parameters.length > 0 ? `{${parameters.join(", ")},}` : ""});

  factory ${name}.fromJson(Object? document, [String place = '']) {
    ${members.length > 0 ? "final members = " : ""}Members.of(document, place);
    return ${members.length > 0 ? "" : "const "}${name}(${reads.join("\n")});
  }

${functions}${fields.join("\n")}
  ${over}Map<String, Object?> toJson() => {${members.map(memberWritten).join("\n")}};

  @override
  String toString() => ${quoted(`${name}(${members.map((each) => each.wire).join(", ")})`)};
}
`;
}

function wordsText(name, list) {
    // The list itself takes this name.
    const names = new Map([["values", "values"]]);
    for (const each of list) {
        const dart = word(each, name);
        if (names.has(dart)) fail(name, `the words ${names.get(dart)} and ${each} have one name in Dart`);
        names.set(dart, each);
    }
    names.delete("values");
    const lines = [...names].map(([dart, each]) => `  static const ${dart} = ${quoted(each)};\n`);
    return `/// The known words; a later version may add one.\nabstract final class ${name} {\n${lines.join("")}\n  static const values = [${[...names.keys()].join(", ")}];\n}\n`;
}

function libraryText(library) {
    const implemented = (name) => [...library.unions].filter(([, of]) => of.includes(name)).map(([union]) => union);
    const parts = [];
    for (const [name, content] of library.models) parts.push([name, modelText(name, content, implemented(name))]);
    for (const [name, list] of library.words) parts.push([name, wordsText(name, list)]);
    for (const [name, of] of library.unions) {
        const text = `/// ${of.map((each) => `[${each}]`).join(" or ")}.\nsealed class ${name} {\n  Map<String, Object?> toJson();\n}\n`;
        parts.push([name, text]);
    }
    return parts.sort(([a], [b]) => (a < b ? -1 : a > b ? 1 : 0)).map(([, text]) => text);
}

function contractText(contract) {
    const calls = contract.calls.map(({ name, path, method, streams }) => {
        const more = [method === "POST" ? "" : `, method: ${quoted(method)}`, streams === "once" ? "" : `, streams: Streams.${streams}`];
        return `    ContractCall(${quoted(name)}, ${quoted(path)}${more.join("")}),\n`;
    });
    const errors = [...contract.errors]
        .sort(([a], [b]) => (a < b ? -1 : 1))
        .map(([name, status]) => `    ListedError(${quoted(name)}, ${status}),\n`);
    const listed = errors.length > 0 ? `\n  static const errors = [\n${errors.join("")}  ];\n` : "";
    return `/// The contract's name, version, calls${errors.length > 0 ? " and errors" : ""}.
abstract final class ${contract.name}Contract {
  static const name = ${quoted(contract.name)};
  static const major = ${contract.major}, minor = ${contract.minor};

  static const calls = ${calls.length > 0 ? "" : "<ContractCall>"}[\n${calls.join("")}  ];
${listed}}
`;
}

function callText(contract, call) {
    const name = member(lower(call.name), call.place);
    const target = `${contract.name}Contract.name, ${quoted(call.name)}, request.toJson(), ${reader(call.answer)}`;
    const answer = dartType(call.answer);
    const request = `${call.request.name} request`;
    const methods = [];
    if (call.streams !== "only") {
        methods.push(`${doc(call.description, "  ")}  Future<${answer}> ${name}(${request}) => _caller.once(${target});\n`);
    }
    if (call.streams !== "once") {
        const about = call.streams === "only" ? call.description : `As [${name}], each answer as it comes.`;
        methods.push(`${doc(about, "  ")}  Stream<${answer}> ${name}Stream(${request}) => _caller.stream(${target});\n`);
    }
    return methods.join("\n");
}

function plannerCallText(call) {
    if (call.streams === "only") return "";
    const name = member(call.name, call.place);
    const inPath = new Map();
    const segments = call.path.slice(1).split("/").map((segment) => {
        const parameter = /^\{(.+)\}$/.exec(segment)?.[1];
        if (!parameter) return quoted(segment);
        inPath.set(parameter, member(parameter, call.place));
        return inPath.get(parameter);
    });
    const named = [];
    const query = [];
    let seen = "";
    for (const parameter of call.parameters) {
        if (parameter.in === "path") {
            if (!inPath.has(parameter.name)) fail(call.place, `${parameter.name} is not in the path`);
            continue;
        }
        const dart = member(camel(parameter.name, call.place), call.place);
        const type = bare(this_(parameter, call.place));
        named.push(parameter.required ? `required ${type} ${dart}` : `${type}? ${dart}`);
        if (parameter.in === "query") query.push(`${quoted(parameter.name)}: ${dart}`);
        else if (parameter.name.toLowerCase() === "if-none-match" && call.tagged) seen = `, seen: ${dart}`;
        else fail(call.place, `the header ${parameter.name}`);
    }
    const parameters = [...inPath.values()].map((each) => `String ${each}`);
    let body = "";
    if (call.request) {
        const optional = !call.bodyRequired;
        parameters.push(`${bare(call.request)}${optional ? "?" : ""} request`);
        body = `, body: ${written({ ...call.request, nullable: optional }, "request")}`;
    }
    if (call.answer.kind === "file" && call.request) fail(call.place, "a body before an answer that is a file");
    if (call.file) {
        if (inPath.has("file") || !["nothing", "model"].includes(call.answer.kind)) fail(call.place, "a file sent so");
        parameters.push("Uint8List file");
        body = ", file: file";
    }
    if (named.length > 0) parameters.push(`{${named.join(", ")}}`);
    const plain = inPath.size === 0 && query.length === 0;
    const target = plain
        ? quoted(call.path)
        : `PlannerCaller.target([${segments.join(", ")}]${query.length > 0 ? `, {${query.join(", ")}}` : ""})`;
    const start = `${quoted(call.name)}, ${quoted(call.method)}, ${target}`;
    const how = {
        nothing: () => ["void", `nothing(${start}${body})`],
        bytes: () => ["Uint8List", `bytes(${start})`],
        file: () => ["WireResponse", `file(${start})`],
    }[call.answer.kind];
    const [answer, made] = how
        ? how()
        : call.tagged
          ? [`Tagged<${dartType(call.answer)}>`, `tagged(${start}, ${reader(call.answer)}${seen})`]
          : [dartType(call.answer), `json(${start}, ${reader(call.answer)}${body})`];
    return `${doc(call.description, "  ")}  Future<${answer}> ${name}(${parameters.join(", ")}) => _caller.${made};\n`;
}

/** The type of a parameter, which is a text, a number, a flag or a list of them. */
function this_(parameter, place) {
    const one = (schema) =>
        ({ integer: "whole", number: "fraction", boolean: "flag" })[schema.type] ?? (schema.type === "array" ? undefined : "text");
    if (parameter.schema.type !== "array") return { kind: one(parameter.schema) };
    if (parameter.explode === false) fail(place, `the list ${parameter.name} in one value`);
    return { kind: "list", of: { kind: one(parameter.schema.items) ?? fail(place, "a list of lists") } };
}

function clientText(contract) {
    // A command line has documents and no calls.
    if (contract.calls.length === 0) return "";
    const caller = contract.planner ? "PlannerCaller" : "Caller";
    const made = contract.planner ? `PlannerCaller(transport, ${contract.name}Contract.name)` : "Caller(transport)";
    const about = contract.planner
        ? "/// Calls Planner. A refusal is thrown as a [PlannerRefusal], an answer that is none of the contract's as a\n" +
          "/// [BrokenAnswer], and what the transport throws unchanged.\n"
        : `/// Calls ${contract.name}. An error the contract names is thrown as a [ContractError], an answer that is none of the\n` +
          "/// contract's as a [BrokenAnswer], and what the transport throws unchanged.\n";
    const methods = contract.calls
        .map((call) => (contract.planner ? plannerCallText(call) : callText(contract, call)))
        .filter((text) => text !== "");
    return `${about}final class ${contract.name}Client {
  ${contract.name}Client(Transport transport) : _caller = ${made};
  final ${caller} _caller;

${methods.join("\n")}}
`;
}

const WIRE = "package:porelo_contracts_wire/wire.dart";

function main([folder, ...files]) {
    if (!folder || files.length === 0) fail("usage", "generate-dart.mjs <lib folder> <file.json>...");
    const common = new Library();
    const contracts = files.map((file) => new Contract(file, common).read());
    const texts = new Map();
    for (const contract of contracts) {
        for (const name of [`${contract.name}Contract`, `${contract.name}Client`]) {
            if (contract.own.names().includes(name)) fail(contract.file, `the name ${name} is met twice`);
        }
        const clash = contract.own.names().filter((name) => contract.reached.has(name));
        if (clash.length > 0) fail(contract.file, `${clash} are models of its own and of Common`);
        const shown = [...contract.reached].sort().join(", ");
        const bytes = contract.calls.some((call) => call.file || call.answer?.kind === "bytes") ? "import 'dart:typed_data';\n\n" : "";
        const parts = [contractText(contract), clientText(contract), ...libraryText(contract.own)].filter((part) => part !== "");
        const code = parts.join("").replace(/^ *\/\/.*$/gm, "");
        const used = [...contract.reached].some((name) => new RegExp(`\\b${name}\\b`).test(code));
        const head =
            doc(`The contract ${contract.name} ${contract.major}.${contract.minor}.\n\n${contract.document.info.description ?? ""}`) +
            `library;\n\n${bytes}import '${WIRE}';\n` +
            (used ? "\nimport 'common.dart';\n" : "") +
            `\nexport '${WIRE}';\n` +
            (shown ? `\nexport 'common.dart' show ${shown};\n` : "");
        const file = `${snake(contract.name)}.dart`;
        if (texts.has(file) || file === "common.dart") fail(contract.file, `the library ${file} is met twice`);
        texts.set(file, [head, ...parts].join("\n"));
    }
    if (common.names().length > 0) {
        const head = `/// The models several contracts share.\nlibrary;\n\nimport '${WIRE}';\n`;
        texts.set("common.dart", [head, ...libraryText(common)].join("\n"));
    }
    mkdirSync(folder, { recursive: true });
    // A library whose contract is gone goes too.
    for (const old of readdirSync(folder)) if (old.endsWith(".dart") && !texts.has(old)) rmSync(join(folder, old));
    for (const [file, text] of texts) writeFileSync(join(folder, file), text);
}

try {
    main(process.argv.slice(2));
} catch (error) {
    console.error(`generate-dart: ${error.message}`);
    process.exit(1);
}
