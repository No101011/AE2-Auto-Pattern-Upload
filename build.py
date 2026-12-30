"""Build the GTNH 2.9.3 overlay from the unmodified C-H716 290-Fix JAR."""
import argparse
import hashlib
import json
import os
import shutil
import subprocess
from pathlib import Path
from tempfile import TemporaryDirectory
from zipfile import ZIP_DEFLATED, ZipFile, ZipInfo

ROOT = Path(__file__).resolve().parent
BASE_SHA = "666527c2e55b9b2e98158f03f24cdc0824ef1209b2c86f8c7e18e80cf2e51b63"
NAME = "ae2_auto_pattern_upload-2.0.0-GTNH_293-Fix9-CN2-UI-LayoutExp2-Mixed.jar"
MOD = "com/gali/ae2_auto_pattern_upload/"
GUI = MOD + "client/gui/"
EXPORTS = ["--add-exports=java.base/jdk.internal.org.objectweb.asm" + s + "=ALL-UNNAMED"
           for s in ("", ".tree", ".tree.analysis")]


def cp(*paths):
    return os.pathsep.join(map(str, paths))


def run(work, *args):
    subprocess.run(args, cwd=work, check=True)


def compile8(work, dest, sources, *deps):
    run(work, "javac", "-encoding", "UTF-8", "--release", "8", "-proc:none",
        "-cp", cp(*deps) or ".", "-d", dest, *sorted(sources))


def write_jar(path, entries, original):
    # Preserve metadata and order from the input, including its license and credits.
    with ZipFile(path, "w") as out:
        for name, data in entries.items():
            info = original.get(name)
            if info is None:
                stamp = (2026, 12, 29, 0, 0, 0)
                if name.endswith("/Routing293.class"):
                    stamp = (2026, 12, 25, 0, 0, 0)
                elif name.endswith("/ProviderLabelButton.class"):
                    stamp = (2026, 12, 29, 17, 28, 8)
                info = ZipInfo(name, stamp)
                info.create_system = 0
                info.compress_type = ZIP_DEFLATED
            out.writestr(info, data)


def resources(entries):
    entries["mcmod.info"] = entries["mcmod.info"].replace(
        b'"version": "2.0.0"', b'"version": "2.0.0-GTNH_293-Fix9"')
    for cls in ("CommonProxy", "MyMod", "Tags"):
        key = MOD + cls + ".class"
        entries[key] = entries[key].replace(b"293-Fix6", b"293-Fix9")
    config = "mixins.ae2_auto_pattern_upload.json"
    mixins = json.loads(entries[config])
    mixins["client"].append("ae2.TerminalWheelMixin")
    entries[config] = json.dumps(mixins, indent=2).encode()
    prefix = "assets/ae2_auto_pattern_upload/lang/"
    labels = (ROOT / "labels.txt").read_text(encoding="utf8").splitlines()
    translations = dict(line.split("=", 1) for line in labels if line)
    extra = "\n"
    for key, value in translations.items():
        key = key.lower().replace(" ", "_").replace(":", "_")
        extra += f"gui.ae2_auto_pattern_upload.suffix.{key}={value}\n"
    entries[prefix + "zh_CN.lang"] += extra.encode()
    for lang, words in [("zh_CN", ("接口名称", "数量", "空位")), ("en_US", ("Provider", "Qty", "Free"))]:
        for key, word in zip(("name", "count", "slots"), words):
            entries[prefix + lang + ".lang"] += f"\ngui.ae2_auto_pattern_upload.layout.{key}={word}\n".encode()


def build(work, args):
    mods = args.mods.resolve()
    ae = mods / "appliedenergistics2-rv3-beta-1104-GTNH.jar"
    gt = mods / "gregtech-5.09.54.279.jar"
    lib = mods / "gtnhlib-0.11.60.jar"
    nei = mods / "NotEnoughItems-2.8.178-GTNH.jar"
    mix = mods / "+unimixins-all-1.7.10-0.3.1.jar"
    for dep in (ae, gt, lib, nei, mix):
        if not dep.is_file():
            raise FileNotFoundError(dep)
    if hashlib.sha256(args.base.read_bytes()).hexdigest() != BASE_SHA:
        raise SystemExit("Expected the original 2.0.0-GTNH_290-Fix.jar, SHA-256 " + BASE_SHA)
    with ZipFile(args.base) as z:
        original = {i.filename: i for i in z.infolist()}
        data = {n: z.read(n) for n in original}

    run(work, "javac", "-encoding", "UTF-8", *EXPORTS, "-d", "tools",
        *sorted((ROOT / "tools").glob("*.java")))
    for group in ("base", "nei", "gui", "wheel"):
        compile8(work, group, (ROOT / "stubs" / group).glob("*.java"), "base")
    compile8(work, "lang", [ROOT / "tests" / n for n in ("Materials.java", "StatCollector.java")])
    classes = work / "classes"
    (classes / GUI).mkdir(parents=True)
    intermediate = work / "input.jar"

    def patch(tool, *extra):
        write_jar(intermediate, data, original)
        run(work, "java", *EXPORTS, "-cp", "tools", tool, intermediate, *extra)
        for path in classes.rglob("*.class"):
            data[path.relative_to(classes).as_posix()] = path.read_bytes()

    # Only existing classes are transformed in these passes. Compile helpers once
    # against the final signatures, never against the older upstream Gradle sources.
    for tool in ("Patch4", "Patch5", "PatchCN", "Patch6"):
        patch(tool)
    patch("PatchUI", "tools/screen.class")
    screen = GUI + "GuiProviderSelect.class"
    (classes / screen).write_bytes((work / "tools/screen.class").read_bytes())
    data[screen] = (classes / screen).read_bytes()
    for tool in ("Patch7", "PatchLayout", "PatchOrder", "PatchSearch"):
        patch(tool)
    data[screen] = (work / "tools/screen.class").read_bytes()
    resources(data)
    write_jar(intermediate, data, original)
    sources = {p.stem: p for p in (ROOT / "src").rglob("*.java")}

    def helpers(names, *deps):
        compile8(work, "helpers", [sources.pop(n) for n in names.split()], *deps)

    helpers("Routing293 UploadTargets FillOrder", ae, intermediate, lib, "base")
    helpers("BookmarkAmount", "nei", "base", intermediate, nei)
    helpers("TerminalWheelMixin", "wheel", intermediate, mix, ae, nei, "base", "gui")
    helpers("ProviderSuffixCN LensNames", gt, intermediate, "lang", "base")
    helpers("ProviderLabelButton ProviderFormat ProviderLayout LensGrid NumberSearch ShapeNames SuffixLabels",
            "gui", "helpers", intermediate, "lang", "base")
    if sources:
        raise ValueError(f"Unregistered classes: {sources}")
    for name in ("Routing293", "ProviderSuffixCN", "BookmarkAmount", "ProviderLabelButton",
                 "UploadTargets", "ProviderFormat", "ProviderLayout", "LensGrid", "NumberSearch",
                 "ShapeNames", "TerminalWheelMixin", "FillOrder", "LensNames", "SuffixLabels"):
        for p in sorted((work / "helpers").rglob(name + "*.class")):
            data[p.relative_to(work / "helpers").as_posix()] = p.read_bytes()

    # Each display patch consumes the previous version of ProviderLayout.
    for tool, suffix in [("PatchLenses", "LayoutExp2"), ("PatchSuffix", "LayoutExp2-Lens")]:
        intermediate = work / (suffix + ".jar")
        write_jar(intermediate, data, original)
        run(work, "java", *EXPORTS, "-cp", "tools", tool, intermediate)
        data[GUI + "ProviderLayout.class"] = (work / "tools/display.class").read_bytes()

    result = work / NAME
    write_jar(result, data, original)
    run(work, "java", *EXPORTS, "-cp", "tools", "Verify", result)
    if args.test:
        mc, gson = (p.resolve() for p in args.test)
        deps = (result, "gui", "lang", "base", gson)
        compile8(work, "tests", (ROOT / "tests").glob("*.java"), *deps)
        for test, params in [("TestGui", ["exp"]), ("TestLenses", [mc, "true"]),
                             ("TestSuffix", ["true"]), ("TestMixed", ["true"])]:
            run(work, "java", "-Xverify:all", "-Dfile.encoding=UTF-8", "-cp", cp("tests", *deps),
                GUI.replace("/", ".") + test, *params)
    if args.compare:
        with ZipFile(args.compare) as ref, ZipFile(result) as built:
            changed = {n for n in ref.namelist() if n not in data or ref.read(n) != built.read(n)}
            changed.update(set(data) - set(ref.namelist()))
            if changed:
                raise SystemExit("Different entries: " + ", ".join(sorted(changed)))
            print(f"Identical contents: {len(data)} entries")
    dest = ROOT / "build" / NAME
    dest.parent.mkdir(exist_ok=True)
    shutil.copyfile(result, dest)
    print(hashlib.sha256(dest.read_bytes()).hexdigest(), dest)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("base", type=Path)
    parser.add_argument("mods", type=Path)
    parser.add_argument("--test", nargs=2, type=Path, metavar=("MC_CLIENT", "GSON"))
    parser.add_argument("--compare", type=Path, metavar="REFERENCE_JAR")
    with TemporaryDirectory() as tmp:
        build(Path(tmp), parser.parse_args())
