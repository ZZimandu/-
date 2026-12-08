import axios from "axios";
import { NextResponse } from "next/server";

type KakaoPlace = {
  id: string;
  place_name: string;
  category_name: string;
  road_address_name: string;
  address_name: string;
  phone: string;
  place_url: string;
};

type KakaoSearchResponse = {
  documents: KakaoPlace[];
};

export async function POST(request: Request) {
  let body: { query?: unknown };

  try {
    body = await request.json();
  } catch {
    return NextResponse.json(
      { error: "Request body must be valid JSON." },
      { status: 400 },
    );
  }

  const query = typeof body.query === "string" ? body.query.trim() : "";

  if (!query) {
    return NextResponse.json(
      { error: "Enter a place name to search." },
      { status: 400 },
    );
  }

  const key = process.env.KAKAO_REST_API_KEY;

  if (!key) {
    return NextResponse.json(
      { error: "Kakao API key is not configured." },
      { status: 500 },
    );
  }

  try {
    const response = await axios.get<KakaoSearchResponse>(
      "https://dapi.kakao.com/v2/local/search/keyword.json",
      {
        params: { query },
        headers: {
          Authorization: `KakaoAK ${key}`,
        },
        timeout: 10000,
      },
    );

    return NextResponse.json({ places: response.data.documents });
  } catch (error) {
    if (axios.isAxiosError(error)) {
      console.error("Kakao request failed:", error.response?.status);
    } else {
      console.error("Place search failed.");
    }

    return NextResponse.json(
      { error: "Kakao search failed." },
      { status: 502 },
    );
  }
}
