param([switch]$Mysql)
# Creates/repairs .env: asks for Gmail + app password if missing, and makes a valid email-code secret.
$f = '.env'
$map = [ordered]@{}
if (Test-Path $f) {
  foreach ($l in (Get-Content $f)) {
    $i = $l.IndexOf('=')
    if ($i -gt 0) { $map[$l.Substring(0,$i).Trim()] = $l.Substring($i+1).Trim() }
  }
}
if (-not $map.Contains('DB_USERNAME'))   { $map['DB_USERNAME'] = 'sa' }
if (-not $map.Contains('DB_PASSWORD'))   { $map['DB_PASSWORD'] = '' }
if (-not $map.Contains('APP_UPLOAD_DIR')){ $map['APP_UPLOAD_DIR'] = './uploads' }

if (-not $map['MAIL_USERNAME'] -or -not $map['MAIL_PASSWORD']) {
  Write-Host ''
  Write-Host 'Email setup: verification codes are sent through your Gmail.' -ForegroundColor Cyan
  $u = Read-Host 'Your Gmail address'
  Write-Host 'Now the 16-letter Gmail APP PASSWORD (not your normal password).'
  Write-Host 'Make one: Google Account > Security > 2-Step Verification > App passwords'
  $s = Read-Host 'App password (typing is hidden, just paste and press Enter)' -AsSecureString
  $p = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($s))
  $map['MAIL_USERNAME'] = $u.Trim()
  $map['MAIL_PASSWORD'] = ($p -replace '\s','')
}

$ok = $false
try { if ($map['OTP_HMAC_SECRET'] -and [Convert]::FromBase64String($map['OTP_HMAC_SECRET']).Length -ge 32) { $ok = $true } } catch {}
if (-not $ok) {
  $b = New-Object byte[] 48
  [System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b)
  $map['OTP_HMAC_SECRET'] = [Convert]::ToBase64String($b)
}

if ($Mysql) {
  # Separate database + user so nothing existing in your MySQL is touched.
  if (-not $map['MYSQLHOST'])     { $map['MYSQLHOST'] = 'localhost' }
  if (-not $map['MYSQLPORT'])     { $map['MYSQLPORT'] = '3306' }
  if (-not $map['MYSQLDATABASE']) { $map['MYSQLDATABASE'] = 'gorent_demo' }
  if (-not $map['MYSQLUSER'])     { $map['MYSQLUSER'] = 'gorent' }
  if (-not $map['MYSQLPASSWORD']) { $map['MYSQLPASSWORD'] = 'gorent123' }
}
$out = foreach ($k in $map.Keys) { "$k=$($map[$k])" }
Set-Content -Path $f -Value $out -Encoding ASCII
Write-Host ('Email account: ' + $map['MAIL_USERNAME'] + '  (app password length: ' + $map['MAIL_PASSWORD'].Length + ')')
