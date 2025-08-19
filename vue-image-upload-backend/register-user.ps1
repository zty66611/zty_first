$headers = @{"Content-Type" = "application/json"}
$body = '{"username":"testuser","password":"test123","email":"test@example.com"}'

Write-Host "Sending register request to http://localhost:8080/api/auth/register"
Write-Host "Headers: $headers"
Write-Host "Body: $body"

try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/register" -Method POST -Headers $headers -Body $body -UseBasicParsing
    Write-Host "Response status code: $($response.StatusCode)"
    Write-Host "Response headers: $($response.Headers)"
    Write-Host "Response content: $($response.Content)"
} catch {
    Write-Host "Error: $_"
    if ($_.Exception.Response) {
        $errorResponse = $_.Exception.Response.GetResponseStream()
        $reader = New-Object System.IO.StreamReader($errorResponse)
        $errorContent = $reader.ReadToEnd()
        Write-Host "Error content: $errorContent"
    }
}