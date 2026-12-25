"""Build and test with the same Maven configuration used by CI."""
import shutil
import subprocess
from pathlib import Path

if __name__ == "__main__":
    mvn = shutil.which("mvn")
    if not mvn:
        raise SystemExit("Install Maven 3.9+ and add mvn to PATH.")
    subprocess.run([mvn, "clean", "verify"], cwd=Path(__file__).parent, check=True)
