package org.fuin.porelo.contracts.daemon.machine;

import java.io.IOException;
import org.fuin.porelo.contracts.http.Call;

/** What serves Machine. */
public interface MachineServer {
    /**
     * The person's own decisions about how long something holds, from the account's config.yml as
     * porelod read it at its start: whole days, each 1 to 3650, never multiplied by a time factor.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    AccountSettingsAnswer accountSettings(Call<AccountSettingsRequest> call) throws IOException;

    /**
     * A checkout on this machine: the branch it is on, "" when it is on none, and the address of
     * its remote origin without a credential, "" when it has none. Reads the disk alone and asks no
     * remote address. A path that is not absolute answers InvalidParameter.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    CheckoutAnswer checkout(Call<CheckoutRequest> call) throws IOException;

    /**
     * Whether this machine can actually run a task.
     *
     * <p>Every dependency below fails far from its cause - without nft a container comes up with no
     * ruleset, without nsenter a clearance decision cannot reach a running task - so today a person
     * learns about them by starting work and watching it behave strangely. This is the question
     * they cannot otherwise ask: is this machine able to do the thing I am about to ask of it.
     *
     * <p>It runs external programs to find out, so it takes a moment and is not something to poll.
     * It is still a read: nothing here changes anything.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    DoctorAnswer doctor(Call<DoctorRequest> call) throws IOException;

    /**
     * The folders in one folder of this machine, one level, with the account's own rights. Reads
     * names alone, never what a file holds, and starts no program. Links to folders are among them.
     *
     * <p>Without path it is the account's home. Sorted by name, case ignored, at most 1000 entries
     * in one answer; next is the from of the entries after them, absent when there are none. Each
     * call reads the folder anew. It takes as long as the file system does: a client sets its own
     * limit. A path that is not absolute answers InvalidParameter.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    FolderAnswer folder(Call<FolderRequest> call) throws IOException;

    /**
     * What this machine carries of Porelo: the installation's kind and each feature's state, with
     * every holder of an installed feature. Where the installation's entry is installed
     * (porelo-host-collection), it alone says how the features stand, asked with the account's own
     * rights; without it they are read from the installation's records under /etc/porelo-host, for
     * the filter from the package database and for gVisor from its own files. A read: it changes
     * nothing. Refused with InstallationUnread when host.yml is there and cannot be read, is not
     * root's alone, or names no kind the installation writes: never answered as minimal.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    InstallationAnswer installation(Call<InstallationRequest> call) throws IOException;

    /**
     * The four factors this machine's time limits follow, from limits: in the account's config.yml,
     * as porelod read it at its start. A client passes line on unchanged as --limits to a Porelo
     * program it starts, and applies the factors to its own limits; what it starts before it can
     * ask uses the factors it last read from this machine, or all four at 1.0. Read once per
     * connection.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    LimitsAnswer limits(Call<LimitsRequest> call) throws IOException;

    /**
     * The methods an MCP client is never offered as tools, whatever their marker says: Porelo's own
     * hand-kept list, named one by one and never guessed from a name. Each name is a method's name
     * without the contract, as a tool is named.
     *
     * <p>Which methods a client may offer comes from each method's marker in this description, its
     * x-mcp: true, or false and a reason. A client offers only methods marked true and refuses
     * every one never names as well, so a fault on one side alone opens nothing; no method never
     * names is marked true.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    McpMethodsAnswer mcpMethods(Call<McpMethodsRequest> call) throws IOException;

    /**
     * Which node answers here.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    NodeAnswer node(Call<NodeRequest> call) throws IOException;

    /**
     * The daemon's own process, as the kernel shows it to that process.
     *
     * <p>The daemon holds the vault's reads and is therefore not dumpable: its entries under
     * /proc/&lt;pid&gt; belong to root, and its own user can no longer read where it runs from.
     * This is how a client learns which binary answers on the socket, for instance after an update.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    ProcessAnswer process(Call<ProcessRequest> call) throws IOException;

    /**
     * What porelo tighten changes, or would: everything Porelo left under the data and state
     * directories and ~/porelo/reviews that anyone but this account can read, write or enter. What
     * a task reads through a mount, and what a build copies into an image, is open on purpose and
     * never listed. A person decides this; nothing calls it for them.
     *
     * <p>A dry run changes nothing and lists the same changes the run makes, except one the file
     * system refuses only when asked, which the run then lists in left. Refused with Failed when a
     * directory cannot be looked through.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    TightenAnswer tighten(Call<TightenRequest> call) throws IOException;
}
