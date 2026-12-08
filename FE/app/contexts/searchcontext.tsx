"use client";

import { createContext, useState, type ReactNode } from "react";

type SearchContextValue = {
  search: string;
  setSearch: (search: string) => void;
};

export const SearchContext = createContext<SearchContextValue | null>(null);

export function SearchProvider({ children }: { children: ReactNode }) {
  const [search, setSearch] = useState("");

  return (
    <SearchContext value={{ search, setSearch }}>{children}</SearchContext>
  );
}
