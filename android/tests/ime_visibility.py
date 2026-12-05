"""Read the actual IME inset visibility from Android window-manager diagnostics."""
import re

def ime_visibility(dump):
    # API 35: actual InsetsSource, not mInputShown, mInitiallyVisible,
    # visibleFrame, or stale client flags. Require consistent explicit values.
    values=re.findall(r"(?m)^\s*(?:mSource=)?InsetsSource\s+id=[^\s]+\s+type=ime\b[^\r\n]*?\bvisible=(true|false)\b",dump)
    if not values or len(set(values))!=1:
        return None
    return values[0]=="true"
