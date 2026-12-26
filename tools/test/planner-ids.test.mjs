// The planner takes an id as the tracker's adapter gives it: no pattern asks for the form of one tracker.
import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { test } from "node:test";

const { schemas } = JSON.parse(
    readFileSync(new URL("../../generated/openapi/3.1/planner.json", import.meta.url), "utf8"),
).components;
const takes = (schema) => (text) => new RegExp(schema.pattern).test(text);
const member = (model, name) => schemas[model].properties[name];

const IDS = ["NOMBA-123456", "web#502", "ST291", "B540.1", "a".repeat(128)]; // not-a-citation
const NO_IDS = ["", "a/b", "a..b", "a:b", "a@b", "a,b", "a b", "a\nb", "a\n", "#5", "-a", ".a", "ä", "a".repeat(129)];

// Harm: an issue of another tracker is refused as malformed, or an id breaks out of a path or of the planner's lists.
for (const [name, schema] of Object.entries({
    StoryId: schemas.StoryId,
    IssueId: schemas.IssueId,
    "HeldChange.target": member("HeldChange", "target"),
    "HeldCommand.target": member("HeldCommand", "target"),
})) {
    test(`${name} takes an id of any tracker and refuses what the planner joins ids with`, () => {
        assert.deepEqual(IDS.filter((id) => !takes(schema)(id)), []);
        assert.deepEqual(NO_IDS.filter(takes(schema)), []);
    });
}

// Harm: a task's issue is refused for its tracker, or is read as an option or as two words.
test("a task's issue is what a commit message names, of any tracker", () => {
    const mention = takes(schemas.TrackerIssue);
    assert.deepEqual(["shop/web#502", "NOMBA-123456", "#5", "!".repeat(200)].filter((one) => !mention(one)), []);
    assert.deepEqual(["", "-a", "a b", "a\n", "a/../b", "ä", "a".repeat(201)].filter(mention), []);
});

// Harm: a given file leaves its folder or hides.
test("a given file's name is a plain file name of any id", () => {
    const file = takes(member("GivenFile", "name"));
    assert.deepEqual(["NOMBA-123456.md", "web-502.md", "B540.1.md", `${"a".repeat(140)}.md`].filter((one) => !file(one)), []); // not-a-citation
    assert.deepEqual(["a/b.md", "../a.md", "a..md", ".a.md", "a#5.md", "a.txt", "a.md\n", ".md", `${"a".repeat(141)}.md`].filter(file), []);
});

test("a sort key is printable ASCII and a short name one line, each of 1 to 200 characters", () => {
    const [key, short] = [takes(schemas.SortKey), takes(schemas.ShortName)];
    assert.deepEqual(["web#0000000502", "a", "a b", "a".repeat(200)].filter((one) => !key(one)), []);
    assert.deepEqual(["", "a\n", "ä", "a".repeat(201)].filter(key), []);
    assert.deepEqual(["#502", "NOMBA-123456", "ä b", "a", "a".repeat(200)].filter((one) => !short(one)), []);
    assert.deepEqual(["", "a\nb", "a\n", "a\u2028b", "a".repeat(201)].filter(short), []);
});
