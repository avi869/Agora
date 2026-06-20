import urllib.request
import os

# Create scratch directory if not exists
os.makedirs("c:/Agora/scratch", exist_ok=True)

# Download Packer.py and AccessToken2.py from Agora's official github repository
packer_url = "https://raw.githubusercontent.com/AgoraIO/Tools/master/DynamicKey/AgoraDynamicKey/python3/src/Packer.py"
token_url = "https://raw.githubusercontent.com/AgoraIO/Tools/master/DynamicKey/AgoraDynamicKey/python3/src/AccessToken2.py"

urllib.request.urlretrieve(packer_url, "c:/Agora/scratch/Packer.py")
urllib.request.urlretrieve(token_url, "c:/Agora/scratch/AccessToken2.py")

print("Downloaded Packer.py and AccessToken2.py successfully")
