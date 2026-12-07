import MapView from "@/app/ui/map-view";
import Navbar from "@/app/ui/navbar";

export default function Home() {
  const locations = [
    { id: "1", label: "장소 1", lat: 37.5665, lng: 126.978 },
    { id: "2", label: "장소 2", lat: 37.568, lng: 126.982 },
    { id: "3", label: "장소 3", lat: 37.563, lng: 126.974 },
  ];

  return (
    <>
      <Navbar />
      <div className="flex w-full max-w-3xl flex-1 flex-col items-center">
        <MapView locations={locations} />
      </div>
    </>
  );
}
