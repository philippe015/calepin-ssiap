from ime_visibility import ime_visibility

hidden="""  mCurrentFocus=Window{189c155 u0 fr.philou.calepinssiap/fr.philou.calepinssiap.NativeCalepinActivity}
        InsetsSource id=3 type=ime frame=[0,0][0,0] visibleFrame=[0,1244][720,1280] visible=false flags= sideHint=NONE boundingRects=null
        mSource=InsetsSource id=3 type=ime frame=[0,0][0,0] visibleFrame=[0,1244][720,1280] visible=false flags= sideHint=NONE boundingRects=null
        mControl=InsetsSourceControl mId=3 mType=ime mInitiallyVisible=false
        mInputShown=true
        isInputViewShown=true
"""
assert ime_visibility(hidden) is False
assert ime_visibility(hidden.replace(" visible=false"," visible=true")) is True
assert ime_visibility(hidden+"\n InsetsSource id=3 type=ime frame=[0,800][720,1280] visible=true") is None
assert ime_visibility("mInputShown=true\nmInitiallyVisible=false") is None
assert ime_visibility("") is None
assert ime_visibility("InsetsSource id=4 type=navigationBars frame=[0,0][720,1280] visible=true") is None
print("PASS : visibilité IME réelle, indicateurs périmés, absence et conflit")
