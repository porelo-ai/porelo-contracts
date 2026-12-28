# Setup

Porelo's setup script prepares a machine to run Porelo, says what is on it, and takes Porelo off again. It is a program,
not a server: one POSIX shell file, `porelo-setup.sh`, that is called with options and answers with an exit code and,
where asked, one line of JSON.

**Served by** porelo. **Run by** a person, porelo-host's `up` and the window. porelo and porelo-host both write the
[record](#the-record) of what was added.

For example, asking what is on a machine:

```
$ sh porelo-setup.sh --inspect
```

```json
{"v":1,"system":{"id":"debian","version":"13","name":"Debian GNU/Linux 13","processor":"x86_64"},"supported":true,"systemd":true,"processors":8,"memory":16777216000,"freeDisk":120000000000,"porelo":{"version":"0.5.2"},"accounts":[{"name":"agents","vault":true}]}
```

Every document and member: [the source](https://github.com/porelo-ai/porelo-contracts/blob/main/spec/setup/main.tsp),
generated as [JSON Schema](https://github.com/porelo-ai/porelo-contracts/tree/main/generated/json-schema/setup).

## The options

Setting a machine up:

| Option | Meaning |
|---|---|
| `--user <name>` | The account tasks run as, `agents` without it. One that is there is taken as it is; a further call with another name sets up a further account |
| `--distribution <d>` | The published distribution to install from: that of the installed Porelo without it, else `releases` |
| `--with <package>` | Installs this package too; may be given several times |
| `--with-gvisor` | Installs the pinned gVisor runtime too |
| `--without filter` | Leaves out the message filter, so nothing a task sends is screened. Asked to be confirmed at a terminal; elsewhere the filter stays unless `--unsafe-confirmed` is given too |
| `--without account` | Makes no account, linger or subordinate ids |
| `--without porelo` | Sets up the package key, the package source and podman's parts only |
| `--unsafe-confirmed` | Confirms `--without filter` without asking |
| `--between-users off` | Takes away what an earlier version set up for messages between the accounts of a machine |
| `--close-server` | Closes the firewall but for SSH and lets only keys log in, for every account of the machine, one made later too; root still logs in with its key |
| `--list` | Prints what this machine could install, and changes nothing |
| `--json` | One JSON object on standard output: with `--list` what could be installed, else [what this run changed](#what-a-run-changed) |
| `--show` | Prints every command and runs none |
| `--os-release <file>` | Reads the system's description from this file |
| `--help` | Prints the options |

Looking, and taking off:

| Option | Meaning |
|---|---|
| `--inspect` | Prints [what is on the machine](#what-is-on-a-machine). Changes nothing and needs no root |
| `--take-off` | Takes Porelo off, unless something blocks it |
| `--take-off --show` | Prints [what stands before it](#before-taking-off), and changes nothing |
| `--only-account <name>` | With `--take-off`: this account's part alone; everything shared stays |
| `--undo firewall`, `--undo ssh` | With `--take-off`: undoes these too. Without it they stay |
| `--shown <sha256>` | With `--take-off`: goes on only while the answer is still the one that was shown |

- **`--close-server` is never done without the option, and never guessed from the machine.** Where no key can log in as
  the account the run came from, root or the one behind `sudo`, it ends with 5 before anything is changed.
- **`--undo` together with `--only-account` makes no sense** and ends with 2: the firewall and SSH hold for every
  account.
- **A program that shows the answer to a person always gives `--shown`.** Its value is the SHA-256 of the answer's line
  without its line feed, in 64 lower-case hexadecimal digits. The script makes the answer anew under the record's lock
  and compares. Give the same `--only-account` as for `--show`; `--undo` changes nothing in the answer.
- **`--inspect` and `--take-off` print their one line on standard output**, with nothing else there; what is for a
  person goes to standard error.

## Exit codes

| Code | Meaning |
|---|---|
| 0 | done, or already so; `--inspect` and `--take-off --show` answered, also where something blocks |
| 2 | the arguments do not make sense |
| 3 | this operating system is not one Porelo knows how to prepare |
| 4 | not running as root |
| 5 | a check failed, and the machine is not usable as it stands; also a record that is not trusted or holds a line of another form |
| 6 | systemd is missing; nothing was changed |
| 7 | something blocks the taking off, before anything was changed: the answer is printed |
| 8 | the answer is no longer the one `--shown` names: the new one is printed, and nothing was changed |
| 75 | another run holds the record's lock, or another change of porelo-host's installation runs: nothing was changed; try again later |

What blocks comes first: with something in `blocks` the code is 7, whether `--shown` fits or not.

## What a run changed

`SetUpAnswer`, which a run that sets a machine up prints with `--json`; with `--show` it says what would be changed.

```json
{"v":1,"changed":true,"parts":["packages","key","source","porelo","account"]}
```

- **`changed` alone says whether anything was changed**; `parts` is empty exactly where nothing was.
- **A name you do not know is one more part**, never a fault: a later script may name more.

## What is on a machine

`InspectAnswer`, as in the example above. Sizes are in bytes.

- **What cannot be read is left out, never told as "no".** Without `vault`, it is not known whether an account's vault
  is set up; without `accounts`, not for whom Porelo runs. An empty `accounts` says that it runs for nobody.
- **Without `porelo`, none is installed, or the package manager could not be asked.**

## Before taking off

`TakeOffAnswer`: five lists, each entry a `kind` with its values and no sentence. The words are the reader's.

```json
{"v":1,"blocks":[{"kind":"commits","account":"anna","project":"shop","task":"fix-7","count":3},{"kind":"task","account":"anna","name":"fix-7"}],"lost":[{"kind":"vault","account":"anna"},{"kind":"account","name":"agents"}],"goes":[{"kind":"package","name":"porelo"},{"kind":"source"},{"kind":"linger","account":"agents"}],"stays":[{"kind":"package","name":"podman","why":"before"}],"undo":["firewall","ssh"]}
```

- **Show a kind you do not know by its name**, never leave it out, and take an unknown one in `blocks` as blocking.
- **Without `count`, the number is not known**, such as where a task's note cannot be read, or what waits in `commits`
  is no commit. It blocks all the same.
- **Porelo's data in an account that stood before is lost too**: its vault, settings, copies of projects, and what its
  tasks said and printed. The account and the person's own files stay.
- **An account Porelo made goes whole**, named as `account` in `lost`; on an organization's server the people's accounts
  as well, and not while a membership stands, other than as host administrator alone.
- **`undo` names only what can be undone now.** `ssh` is left out while an account that stays has no key in its
  `authorized_keys`.
- **What nobody can assign for certain stays**, with `why` `unrecorded`, the account of a service such as `porelo-forge`
  too.
- **One state gives one line**: the entries stand in a fixed order, and nothing in the answer moves by itself, such as a
  time or a size.

## Who answers and who takes off

The script is the one caller. A person or a program runs one command and joins no answers.

| Part | Asked by | Taken off by |
|---|---|---|
| porelo-host, where `/etc/porelo-host` is there | `/usr/libexec/porelo-host/installation take-off --show` | `installation take-off [--undo firewall] [--undo ssh]` |
| an account's half, run as that account | `porelo setup --uninstall --json` | `porelo setup --uninstall` |

- **Each part answers with a whole `TakeOffAnswer` on one line** and fills only the lists it can speak for. It ends with
  0 when it answered, with 7 when it is told to take off and something blocks, and porelo-host's with 75 as said below;
  any other code means it failed, with the reason on standard error.
- **A part's answer is compact**, so that the script joins the lists without a JSON parser: no space, the lists in the
  order of `TakeOffAnswer`, `kind` first in an entry and its other members in the order of the source, and in a text
  only the characters [the record](#the-record) allows.
- **A part that takes off judges anew first.** It lets nothing new start, such as a task, asks once more what blocks,
  and with something there changes nothing and ends with 7. Where another part was taken off before that, the script
  ends with 5 and says what is left.
- **A part that is there but whose command is missing, fails or answers in another form becomes `unanswered` in
  `blocks`**, with `porelo-host` or `account:<name>` as `part`. It is never left out.
- **porelo-host's `take-off` never waits for another change of its installation**: it ends with 75 at once and has
  changed nothing, and so does the script, which frees the record's lock. With `--show` the script makes it
  `unanswered`.
- **With `--only-account` porelo-host is only asked, with `--show`**, and of its answer only what is in `blocks` for
  that account counts, such as its `membership`. No answer is `unanswered` here too. Its `take-off` is not called.
- **The order**: porelo-host's part, the accounts' halves, linger, subordinate ids and accounts, the packages and the
  source, the record last. A run that broke off is run again.
- **porelo-host leaves in place what its entry runs on**: `porelo`, `porelo-host-collection`, `ansible-core` and the
  packages it recorded that came with them. The script takes the three off for it, whoever recorded them, and after them
  each package porelo-host recorded that nothing that stays needs any more. Their lines stay until then.

gVisor has no line in the record. It is the `feature` `gvisor`, named and taken off by porelo-host where that is
installed, else by the script.

## The record

`/var/lib/porelo/added.jsonl` holds one line for each thing Porelo added to the machine, so that it can be taken off
again and nothing else is. A machine that was set up before there was a record gets none made up.

```json
{"v":1,"by":"porelo-setup","kind":"package","name":"porelo"}
{"v":1,"by":"porelo-setup","kind":"source","path":"/etc/apt/sources.list.d/porelo.list"}
{"v":1,"by":"porelo-setup","kind":"account","name":"agents","uid":1001}
{"v":1,"by":"porelo-setup","kind":"linger","account":"agents"}
{"v":1,"by":"porelo-setup","kind":"subids","account":"anna","ids":"uid","from":231072,"count":65536}
{"v":1,"by":"porelo-setup","kind":"subids","account":"anna","ids":"gid","from":231072,"count":65536}
{"v":1,"by":"porelo-setup","kind":"firewall","path":"/etc/porelo/firewall.nft","unit":"porelo-firewall.service"}
{"v":1,"by":"porelo-setup","kind":"ssh","path":"/etc/ssh/sshd_config.d/00-porelo.conf","passwords":"yes","root":"prohibit-password"}
{"v":1,"by":"porelo-host","kind":"group","name":"porelo-people"}
{"v":1,"by":"porelo-host","kind":"member","group":"porelo-people","account":"anna"}
```

**The form is exact**, since the script has no JSON parser:

- `v`, `by` and `kind` come first, then the kind's members in the order above, all of them and no other. There is no
  space.
- A number is decimal, without a sign, a point or a leading zero.
- A text has at least one character, and only `A-Z`, `a-z`, `0-9` and `. _ + : @ ~ / -`, so nothing in it is ever
  escaped.
- Every line ends with a line feed, the last one too.
- **A line of another form is refused**, with exit code 5, and never skipped or repaired. A `by` or a `kind` not named
  here is another form.

**Writing it:**

- **The line is written before the thing is added.** So a line whose thing is not there is sound. What was there before
  gets no line.
- **A line whose thing is not there takes nothing off, and no answer names it.** Its writer takes it out: an account's
  at once when making it failed, any other at the latest at the start of the writer's next run that adds. So a thing
  somebody else makes later under the same name is not taken for Porelo's.
- **An account is the one that was made only with the uid its line names.** The script chooses the uid before it writes
  the line. One of the same name with another uid is somebody else's and stays.
- **Every writer holds the lock**, `flock` exclusively on `/var/lib/porelo/added.lock`. The script holds it for the
  whole of a run that writes or takes off; porelo-host takes it for each write, in which it reads, checks and appends.
- **A run of the script that finds the lock held waits up to 15 minutes**, says so on standard error, and then ends with
  75. The lock file is never deleted: two runs could then each hold a lock of their own.
- **A program never calls the script while it holds the lock.** porelo-host's `take-off`, called by the script, does not
  take it: the script holds it for both.
- **A writer may take out its own lines once their things are gone.** It writes a new file beside the record and renames
  it over the record; every other line stays byte for byte. The script reads the record anew after porelo-host's
  `take-off`.
- **Who comes first makes the folder and the files**, all root's: `/var/lib/porelo` with mode 0755, the record with 0644
  and the lock with 0600.

**Reading it:**

- **It is trusted only where root owns it and every directory above it, and nobody else can write there.** Otherwise
  nothing is read from it and the run stops with 5.
- **Whoever added a thing undoes it**, by `by`: porelo-host its own lines but for the packages it leaves, the
  script all others.
- **A firewall and SSH are undone by taking the writer's own files away.** `passwords` and `root` hold what stood
  before, for a person to read there; no answer names them. The one `ssh` line of porelo-host stands for its drop-in,
  its key folder and its revocation list together.
- **The script deletes the record last**, and only when nothing it names is left.
