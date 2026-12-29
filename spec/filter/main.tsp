import "@typespec/http";
import "@typespec/openapi";
import "../common/describe.tsp";

using TypeSpec.Http;
using TypeSpec.OpenAPI;

/**
 * A message filter: a program on the host that reads messages from a mailbox's directories, refuses what carries
 * data instead of prose, and answers each. Porelo finds it as the one installed adapter whose describe offers the
 * service `filter` and runs it. It is served over no socket, so this contract has no calls: it holds the documents,
 * and doc/filter.md the command lines, the directories, the message around an answer and the exit codes.
 *
 * All three functions are mandatory, so that screening never quietly falls back to none. No member is a closed
 * list: a word the reader does not know is passed over. A value of another type than the one written here refuses
 * the document, naming the member.
 *
 * An answer about a message carries one of two documents: the Verdict on a message that was judged, or the Refusal
 * of a file that could not be. Only the Refusal has rejectionKind, and by it they are told apart.
 */
@service(#{ title: "Filter" })
@info(#{ version: "1.1" })
@extension("x-porelo-contract",
    #{
        service: "filter",
        contract: "Filter",
        functions: #[
            #{ name: "mailbox", mandatory: true, since: 0, calls: #[] },
            #{ name: "inbound", mandatory: true, since: 0, calls: #[] },
            #{ name: "screen", mandatory: true, since: 0, calls: #[] }
        ],
    }
)
namespace Porelo.Filter;

/** What `describe` prints, on one line. */
model DescribeAnswer {
    /** The program's name, which is the name of its directory. */
    adapter: string;

    /** One service, `filter`, of the contract `Filter`; it takes no credential. */
    services: Common.Service[];
}

/** The program that judged. */
model Tool {
    name?: string;
    version?: string;
}

/**
 * One thing a rule found. A filter always writes every member but location, redactedExcerpt, summary and
 * relatedMessageIds.
 */
model Finding {
    /** The rule, as "ENVELOPE/RAW_PART_NOT_ALLOWED". */
    ruleId?: string;

    /** Where in the check it was found, in upper case, as "ENVELOPE" or "FRAME". */
    stage?: string;

    /** "INFO", "SUSPICIOUS" or "BLOCKING". */
    severity?: string;

    category?: string;

    /** The place in the message, when there is one. */
    location?: string;

    /** The part's index, -1 for none. */
    partIndex?: int64;

    /** Where the match starts in the text, -1 for none. */
    start?: int64;

    /** Where the match ends in the text, -1 for none. */
    end?: int64;

    /** What was matched, masked: never in clear text. Given when text was matched. */
    redactedExcerpt?: string;

    /**
     * What it means for a person, in one short sentence in English, as "It looks like encoded data, which could hide a
     * secret." On one line, without markup, and never with a part of the message, not even masked. Findings of the same
     * kind have the same sentence, so a reader can show it once. Given when the message was refused or wouldReject is
     * true: for each finding of severity SUSPICIOUS or BLOCKING, and for those of severity INFO only where there are no
     * others. Absent otherwise. Where such a message has none at all, a reader says that the filter gave no short
     * reason.
     */
    summary?: string;

    /** Why, in English. */
    reason?: string;

    detector?: string;

    /** The messages it was found across, given only when there are any. */
    relatedMessageIds?: string[];
}

/**
 * The decision on one message. A filter always writes decision, mode, wouldReject, checkedAt, tool, detectors and
 * findings.
 */
model Verdict {
    /** "approved" or "rejected". */
    decision?: string;

    /** "blocking" or "reporting". */
    mode?: string;

    /** Whether blocking would have refused the message; absent means false. */
    wouldReject?: boolean;

    /** The rule that decided, when one did. */
    decidingRule?: string;

    /** The message's id, when it was accepted and has a usable one. */
    messageId?: string;

    /** The message's id, when it was refused and has a usable one. */
    rejectedMessageId?: string;

    /** When it was judged, an instant in UTC. */
    checkedAt?: string;

    tool?: Tool;

    /** The detectors that ran; may be empty. */
    detectors?: string[];

    /** Everything found; may be empty. */
    findings?: Finding[];
}

/** The refusal of a file that could not be judged, since it is no message. */
model Refusal {
    /** "rejected". */
    decision?: string;

    /** "unprocessable". */
    rejectionKind: string;

    ruleId?: string;

    /** Why, in English. */
    reason?: string;

    sourceFileName?: string;

    /** The file's SHA-256, in lower-case hexadecimal digits. */
    sourceSha256?: string;

    sourceSizeBytes?: int64;

    /** The message's id, only where one could be found in the file. */
    recoveredMessageId?: string;

    /** When it was read, an instant in UTC. */
    checkedAt?: string;

    tool?: Tool;
    detectors?: string[];
}
