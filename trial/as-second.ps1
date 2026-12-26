# Runs a program as a second, ordinary account of this throwaway runner, made with a random password nobody sees.
# What it runs comes through the environment, since a value that starts with a dash would be read as a parameter.
$Program = $env:TRIAL_PROGRAM; $ArgumentLine = $env:TRIAL_LINE; $Out = $env:TRIAL_OUT
$ErrorActionPreference = 'Stop'
$secret = ConvertTo-SecureString ('Aa1!' + [guid]::NewGuid().ToString('N')) -AsPlainText -Force
if (Get-LocalUser -Name second -ErrorAction SilentlyContinue) {
    Set-LocalUser -Name second -Password $secret
} else {
    New-LocalUser -Name second -Password $secret | Out-Null
    Add-LocalGroupMember -SID S-1-5-32-545 -Member second
}
$who = New-Object System.Management.Automation.PSCredential("$env:COMPUTERNAME\second", $secret)
$run = Start-Process -FilePath $Program -ArgumentList $ArgumentLine -Credential $who -WorkingDirectory 'C:\' `
    -PassThru -RedirectStandardOutput $Out -RedirectStandardError "$Out.err"
if (-not $run.WaitForExit(60000)) { $run.Kill(); Write-Output 'the second account''s program did not end' }
Get-Content $Out, "$Out.err"
