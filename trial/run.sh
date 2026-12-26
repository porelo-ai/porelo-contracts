#!/usr/bin/env bash
# The trial: compiles the library with its stand-ins, then asks the same on the JVM and as a native image.
set -uo pipefail
cd "$(dirname "$0")/.."
jspecify=$1
exe= separator=: windows=
case "$(uname -s)" in MINGW* | MSYS*) exe=.exe separator=';' windows=1 ;; esac
native() { if [ -n "$windows" ]; then cygpath -m "$1"; else printf '%s' "$1"; fi; }
export MSYS_NO_PATHCONV=1 MSYS2_ARG_CONV_EXCL='*'
work=/tmp/porelo-trial
[ -z "$windows" ] || work=/c/porelo-trial
rm -rf -- "${work:?}"
mkdir -p "$work/classes"
cp "$jspecify" "$work/jspecify.jar"
work=$(native "$work")
java=$JAVA_HOME/bin/java$exe
"$JAVA_HOME/bin/javac$exe" -nowarn -d "$work/classes" -cp "$work/jspecify.jar" \
    $(find base/src/main/java http/src/main/java -name '*.java') \
    http/src/test/java/org/fuin/porelo/contracts/http/{Text,TestOperation,Served}.java trial/Trial.java || exit 1
path=$work/classes$separator$work/jspecify.jar
main=org.fuin.porelo.contracts.http.Trial
if [ -n "$windows" ]; then
    # The second account must be able to read the programs, or its refusal would prove nothing.
    icacls "$(cygpath -w "$work")" /grant '*S-1-5-32-545:(OI)(CI)RX' /T /Q | tail -1
    icacls "$(cygpath -w "$JAVA_HOME")" /grant '*S-1-5-32-545:(OI)(CI)RX' /T /Q | tail -1
else
    chmod -R a+rX "$work"
fi

second() { # <socket>: calls it as a second account
    if [ -n "$windows" ]; then
        local line="probe $1"
        [ "$how" = native ] || line="-cp $path $main probe $1"
        TRIAL_PROGRAM=$(cygpath -w "$program") TRIAL_LINE=$line TRIAL_OUT=$(cygpath -w "$work/second.out") \
            powershell -NoProfile -ExecutionPolicy Bypass -File trial/as-second.ps1 2>&1
    elif sudo -n true 2>/dev/null; then
        # From the root folder: the second account may not enter the runner's own.
        (cd / && sudo -n -u nobody "${command[@]}" probe "$1")
    else
        echo "no second account here"
    fi
}

asked() {
    echo "=================== $how"
    "${command[@]}" facts "$work/$how-facts"
    local kind dir
    for kind in closed folder-closed file-closed open; do
        echo "------------------- $how, $kind"
        dir=$work/$how-$kind
        "${command[@]}" serve "$kind" "$dir" >"$work/$how-$kind.log" 2>&1 &
        for _ in $(seq 100); do
            [ ! -e "$dir-control/ready" ] || break
            sleep 0.3
        done
        [ -z "$windows" ] || icacls "$(cygpath -w "$dir")\\d.sock" /L
        "${command[@]}" probe "$dir/d.sock"
        second "$dir/d.sock"
        touch "$dir-control/stop"
        wait
        cat "$work/$how-$kind.log"
    done
}

how=jvm program=$java
command=("$java" -cp "$path" "$main")
asked

printf '%s\n' -cp "$path" --add-modules=jdk.net,jdk.security.auth -H:+ReportExceptionStackTraces -o trial-program \
    "$main" >"$work/image.args"
image=$JAVA_HOME/bin/native-image
[ -z "$windows" ] || image=$image.cmd
(cd "$work" && "$image" @image.args >image.log 2>&1) || { tail -60 "$work/image.log"; exit 1; }
tail -4 "$work/image.log"
[ -n "$windows" ] || chmod a+rx "$work/trial-program"
if [ -n "$windows" ]; then
    icacls "$(cygpath -w "$work")" /grant '*S-1-5-32-545:(OI)(CI)RX' /Q | tail -1
fi
how=native program=$work/trial-program$exe
command=("$program")
asked
