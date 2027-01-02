"""Offline, disposable emulator: check real artwork and artist detail navigation and actions."""
import pathlib
import re
import subprocess
import time
import xml.etree.ElementTree as ET

PKG = "com.ichiyotsu.tokicanvas.test"
ACTIVITY = PKG + "/com.nexio.pixiv.MainActivity"
SYNTHETIC_ID = 9223372036854775806


def adb(*args, input=None):
    return subprocess.run(["adb", *args], input=input, check=True, stdout=subprocess.PIPE, timeout=40).stdout


assert adb("shell", "getprop", "ro.kernel.qemu").strip() == b"1"
assert adb("shell", "id", "-u").strip() == b"0"
adb("shell", "iptables", "-C", "OUTPUT", "!", "-o", "lo", "-j", "REJECT")
adb("shell", "ip6tables", "-C", "OUTPUT", "!", "-o", "lo", "-j", "REJECT")

# Actual startup already wrote the install identity. Retain it and simulate completed
# onboarding only on this disposable offline emulator. Never touch a connected user device.
adb("shell", "am", "force-stop", PKG)
prefs = "shared_prefs/app_settings.xml"
tree = ET.fromstring(adb("exec-out", "run-as", PKG, "cat", prefs))
assert any(x.get("name") == "initial_guide_install" and int(x.get("value", "0")) > 0 for x in tree)
for key, kind, value in [
    ("initial_guide_state", "string", "COMPLETE"),
    ("privacy_consent_version", "int", "1"),
    ("app_language", "string", "zh-CN"),
    ("analytics_enabled", "boolean", "false"),
    ("auto_update_check", "boolean", "false"),
    ("update_reminder", "boolean", "false"),
    ("link_handle", "boolean", "true"),
]:
    for node in list(tree):
        if node.get("name") == key:
            tree.remove(node)
    node = ET.SubElement(tree, kind, {"name": key})
    if kind == "string":
        node.text = value
    else:
        node.set("value", value)
adb("shell", "-T", f"run-as {PKG} sh -c 'cat > {prefs}'", input=ET.tostring(tree, encoding="utf-8", xml_declaration=True))


def open_page(path):
    output = adb("shell", "am", "start", "-W", "-n", ACTIVITY, "-a", "android.intent.action.VIEW",
                 "-d", f"https://www.pixiv.net/{path}/{SYNTHETIC_ID}")
    assert b"Status: ok" in output
    time.sleep(6)


def read_nodes(name):
    adb("shell", "uiautomator", "dump", "/sdcard/detail-dock.xml")
    xml = adb("exec-out", "cat", "/sdcard/detail-dock.xml")
    pathlib.Path("detail-dock-" + name + ".xml").write_bytes(xml)
    pathlib.Path("detail-dock-" + name + ".png").write_bytes(adb("exec-out", "screencap", "-p"))
    nodes = []
    for node in ET.fromstring(xml).iter("node"):
        bounds = list(map(int, re.findall(r"\d+", node.get("bounds", ""))))
        if len(bounds) != 4:
            continue
        x0, y0, x1, y1 = bounds
        labels = set(filter(None, [node.get("text"), node.get("content-desc")]))
        nodes.append((labels, (x0, y0, x1, y1)))
    return nodes


def match(nodes, labels):
    labels = set(labels)
    return sorted(set(bounds for names, bounds in nodes if names & labels))


def bottom_action(nodes, label):
    height = max(b[3] for _, b in nodes)
    candidates = [b for b in match(nodes, label) if (b[1] + b[3]) / 2 > height * .70]
    assert len(candidates) == 1, (label, candidates)
    return candidates[0]


def tap(bounds, pause=1):
    x0, y0, x1, y1 = bounds
    adb("shell", "input", "tap", str((x0 + x1) // 2), str((y0 + y1) // 2))
    time.sleep(pause)


open_page("artworks")
nodes = read_nodes("artwork")
assert match(nodes, ["图文", "Artwork"])
assert not match(nodes, ["评论", "Comments", "回到顶部", "Back to top", "查看大图", "View full image"])
like_labels = ["加星标", "Add to local favorites"]
remove_labels = ["取消星标", "Remove from local favorites"]
like = bottom_action(nodes, like_labels)
assert len(match(nodes, like_labels)) == 1
download = bottom_action(nodes, ["下载", "Download"])
share = bottom_action(nodes, ["分享", "Share"])
link = bottom_action(nodes, ["复制链接", "Copy link"])
centers = [(a[0]+a[2])//2 for a in [like, download, share, link]]
assert centers == sorted(set(centers))
assert max(a[1] for a in [like, download, share, link])-min(a[1] for a in [like, download, share, link]) < 48
# Synthetic local favorite toggles, no account/sync. Undo the fixture state.
tap(like)
nodes = read_nodes("liked")
tap(bottom_action(nodes, remove_labels))
nodes = read_nodes("unliked")
bottom_action(nodes, like_labels)
tap(bottom_action(nodes, ["复制链接", "Copy link"]), pause=.1)
# Clipboard notice is an in-app card shown for 3 seconds.
nodes = read_nodes("link")
assert match(nodes, ["已复制链接", "Link copied"])
open_page("users")
nodes = read_nodes("artist")
assert match(nodes, ["画师", "Artist"])
follow_labels = ["登录后关注", "Follow after signing in", "关注", "Follow", "已关注", "Following"]
bottom_action(nodes, follow_labels)
assert len(match(nodes, follow_labels)) == 1
print("Offline synthetic artwork and artist dock checks passed")
