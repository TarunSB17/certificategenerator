# Script to convert all .tsx files to .jsx
# This script will:
# 1. Find all .tsx files
# 2. Convert TypeScript syntax to JavaScript
# 3. Rename files from .tsx to .jsx

# Get all .tsx files
$tsxFiles = Get-ChildItem -Path . -Recurse -Filter "*.tsx"

foreach ($file in $tsxFiles) {
    Write-Host "Processing file: $($file.FullName)"
    
    # Read the content
    $content = Get-Content $file.FullName -Raw
    
    # Convert TypeScript syntax to JavaScript
    # Remove type annotations
    $content = $content -replace '(\s*:\s*[\w\[\]]+)', ''
    
    # Remove interface declarations
    $content = $content -replace '(\s*interface\s+\w+\s*\{[^}]*\})', ''
    
    # Remove type imports
    $content = $content -replace '(\s*import\s+\{\s*[\w,\s]*\}\s+from\s+\".*\"\s*;)', ''
    
    # Remove type exports
    $content = $content -replace '(\s*export\s+type\s+\w+\s*\{[^}]*\}\s*;)', ''
    
    # Write the converted content
    $newFileName = $file.FullName -replace '\.tsx$', '.jsx'
    Set-Content -Path $newFileName -Value $content
    
    Write-Host "Created: $newFileName"
    
    # Optionally remove the original .tsx file
    # Remove-Item $file.FullName
}

Write-Host "Conversion complete!"
