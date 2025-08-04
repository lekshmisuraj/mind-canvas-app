# check_package_size.py
# Check the estimated package size for Lambda deployment

import subprocess
import sys
import tempfile
import os

def get_package_sizes(requirements_file):
    """Get estimated package sizes for requirements"""
    
    print(f"Checking package sizes for: {requirements_file}")
    print("-" * 50)
    
    try:
        # Read requirements
        with open(requirements_file, 'r') as f:
            lines = f.readlines()
        
        # Extract package names (ignore comments and options)
        packages = []
        for line in lines:
            line = line.strip()
            if line and not line.startswith('#') and not line.startswith('-'):
                # Extract package name (before == or >=)
                pkg_name = line.split('==')[0].split('>=')[0].split('<')[0]
                packages.append(pkg_name)
        
        print(f"Found {len(packages)} packages:")
        for pkg in packages:
            print(f"  - {pkg}")
        
        # Create temporary directory and install packages
        with tempfile.TemporaryDirectory() as temp_dir:
            print(f"\nInstalling packages to temporary directory...")
            
            # Install packages
            cmd = [
                sys.executable, '-m', 'pip', 'install',
                '-r', requirements_file,
                '--target', temp_dir,
                '--no-cache-dir'
            ]
            
            result = subprocess.run(cmd, capture_output=True, text=True)
            
            if result.returncode == 0:
                # Calculate directory size
                total_size = 0
                for dirpath, dirnames, filenames in os.walk(temp_dir):
                    for filename in filenames:
                        filepath = os.path.join(dirpath, filename)
                        total_size += os.path.getsize(filepath)
                
                size_mb = total_size / (1024 * 1024)
                print(f"\nTotal package size: {size_mb:.1f} MB")
                
                if size_mb < 250:
                    print("✅ Package size is within Lambda limits (250MB)")
                else:
                    print("⚠️  Package size exceeds Lambda limits")
                
                return size_mb
            else:
                print(f"Error installing packages: {result.stderr}")
                return None
    
    except Exception as e:
        print(f"Error: {e}")
        return None

def main():
    """Check package sizes for both requirements files"""
    
    print("Lambda Package Size Checker")
    print("=" * 50)
    
    # Check Lambda requirements
    lambda_size = get_package_sizes('requirements.txt')
    
    print("\n" + "=" * 50)
    
    # Check development requirements
    dev_size = get_package_sizes('requirements-dev.txt')
    
    print("\n" + "=" * 50)
    print("Summary:")
    
    if lambda_size:
        print(f"Lambda deployment size: {lambda_size:.1f} MB")
    if dev_size:
        print(f"Development size: {dev_size:.1f} MB")
    
    print("\nRecommendations:")
    print("- Use requirements.txt for Lambda deployment")
    print("- Use requirements-dev.txt for local development")
    print("- Keep Lambda package under 250MB for direct upload")

if __name__ == "__main__":
    main()