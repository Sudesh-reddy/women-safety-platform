$ErrorActionPreference = "Stop"

$env:Path = "C:\Program Files\nodejs;$env:Path"

Set-Location "C:\Users\sudesh reddy\OneDrive\Documents\women-safety-platform\frontend"
& "C:\Program Files\nodejs\npm.cmd" run dev -- --host 0.0.0.0
