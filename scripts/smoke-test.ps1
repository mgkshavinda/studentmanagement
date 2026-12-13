param([string]$BaseUrl = 'http://localhost:8080')
$ErrorActionPreference = 'Stop'
$location = $null
$payload = @{ name='API Demo'; email=('demo-' + [guid]::NewGuid().ToString('N') + '@example.com'); course='Computing'; registrationDate=(Get-Date -Format 'yyyy-MM-dd') }
function Assert-Status($response, $expected) {
    if ([int]$response.StatusCode -ne $expected) { throw "Expected $expected, got $($response.StatusCode)" }
}
function Read-Json($response) {
    $content = $response.Content
    if ($content -is [byte[]]) { $content = [System.Text.Encoding]::UTF8.GetString($content) }
    return ($content | ConvertFrom-Json)
}
function Assert-Error($method, $url, $body, $expected) {
    try {
        Invoke-WebRequest -UseBasicParsing -Method $method -Uri $url -ContentType 'application/json' -Body $body | Out-Null
    } catch {
        if ($null -eq $_.Exception.Response) { throw }
        if ([int]$_.Exception.Response.StatusCode -ne $expected) { throw }
        return
    }
    throw "Expected HTTP $expected"
}
try {
    $created = Invoke-WebRequest -UseBasicParsing -Method Post -Uri "$BaseUrl/api/students" -ContentType 'application/json' -Body ($payload | ConvertTo-Json)
    Assert-Status $created 201
    $location = "$BaseUrl/api/students/$((Read-Json $created).id)"
    Assert-Status (Invoke-WebRequest -UseBasicParsing $location) 200
    Assert-Error Post "$BaseUrl/api/students" ($payload | ConvertTo-Json) 409
    $payload.course = 'Mathematics'
    $updated = Invoke-WebRequest -UseBasicParsing -Method Put -Uri $location -ContentType 'application/json' -Body ($payload | ConvertTo-Json)
    Assert-Status $updated 200
    if ((Read-Json $updated).course -ne 'Mathematics') { throw 'Update was not persisted' }
    Assert-Error Post "$BaseUrl/api/students" '{}' 400
    Assert-Status (Invoke-WebRequest -UseBasicParsing "$BaseUrl/api/students") 200
    $health = Invoke-WebRequest -UseBasicParsing "$BaseUrl/actuator/health/readiness"
    Assert-Status $health 200
    if ((Read-Json $health).status -ne 'UP') { throw 'Database readiness is not UP' }
    Write-Output 'CRUD, validation, conflict and database readiness checks passed.'
} finally {
    if ($location) {
        Assert-Status (Invoke-WebRequest -UseBasicParsing -Method Delete -Uri $location) 204
        Assert-Error Get $location $null 404
        Write-Output 'Demo student deleted; missing-record response verified.'
    }
}
