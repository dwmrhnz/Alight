import json
import pathlib
import urllib.parse
import urllib.request

query = """
[out:json][timeout:30];
(
  node["railway"="station"](-6.65,106.20,-6.05,107.20);
  way["railway"="station"](-6.65,106.20,-6.05,107.20);
);
out center tags;
"""

url = "https://overpass-api.de/api/interpreter"
data = urllib.parse.urlencode({"data": query}).encode("utf-8")
req = urllib.request.Request(url, data=data, headers={"User-Agent": "Alight-Commuter-App/1.0"})

with urllib.request.urlopen(req, timeout=45) as resp:
    raw = json.loads(resp.read().decode("utf-8"))

stations = []
for el in raw.get("elements", []):
    tags = el.get("tags", {})
    name = tags.get("name")
    lat = el.get("lat") or el.get("center", {}).get("lat")
    lon = el.get("lon") or el.get("center", {}).get("lon")
    if name and lat and lon:
        stations.append({
            "name": name,
            "ref": tags.get("ref", ""),
            "operator": tags.get("operator", ""),
            "network": tags.get("network", ""),
            "lat": round(lat, 6),
            "lon": round(lon, 6),
        })

stations.sort(key=lambda x: x["name"])
output_path = pathlib.Path(__file__).resolve().parent / "osm_jabodetabek_raw.json"
with open(output_path, "w", encoding="utf-8") as f:
    json.dump(stations, f, ensure_ascii=False, indent=2)

print(f"Berhasil menarik {len(stations)} stasiun -> {output_path}")
