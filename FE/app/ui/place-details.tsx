"use client";
import axios from "axios";

export default function PlaceDetails() {
  async function testSearch() {
    try {
      const { data } = await axios.post("/api/places", {
        query: "크리스피크림",
      });

      console.log(data);
    } catch (error) {
      console.error("Search failed:", error);
    }
  }

  return <button onClick={testSearch}>Test search</button>;
}
