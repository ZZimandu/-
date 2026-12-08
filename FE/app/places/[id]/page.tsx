import Image from "next/image";
import PlaceDetails from "@/app/ui/place-details";

export default async function PlaceDetailsPage({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  const { id } = await params;

  return (
    <main className="mt-24 flex w-full max-w-3xl flex-col items-center gap-8">
      <div className="flex w-full flex-col items-center gap-8 px-2 md:flex-row md:items-start">
        <Image
          src="/placeholder.png"
          alt="image"
          height={192}
          width={192}
          className="rounded-lg"
        />
        <div className="flex flex-col items-center gap-2 md:items-start">
          <h2 className="text-center text-3xl font-bold md:text-start">
            카페카페카페카페카페카페카페카페카페카페카페
          </h2>
          <p className="text-center md:text-start">주소</p>
        </div>
      </div>
      <p>{id}</p>
      <PlaceDetails />
    </main>
  );
}
