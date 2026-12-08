"use client";
import Link from "next/link";
import { useSearchParams, usePathname, useRouter } from "next/navigation";
import { useDebouncedCallback } from "use-debounce";

export default function Navbar() {
  const searchParams = useSearchParams();
  const pathname = usePathname();
  const { replace } = useRouter();

  const handleSearch = useDebouncedCallback((term: string) => {
    const params = new URLSearchParams(searchParams);
    if (term) {
      params.set("query", term);
    } else {
      params.delete("query");
    }
    replace(`${pathname}?${params.toString()}`);
  }, 300);

  return (
    <nav className="sticky top-0 z-30 flex h-14 w-full justify-center border-b border-taupe-300 bg-taupe-200">
      <div className="flex w-full max-w-3xl min-w-0 flex-1 items-center justify-between gap-2 p-2 md:gap-8">
        <Link
          href="/"
          className="flex w-16 shrink-0 items-center justify-center font-bold whitespace-nowrap"
        >
          찜만두
        </Link>

        {pathname === "/" && (
          <input
            type="text"
            placeholder="여기에 검색"
            onChange={(e) => handleSearch(e.target.value)}
            defaultValue={searchParams.get("query")?.toString()}
            className="flex min-w-0 flex-1 rounded-lg px-4 py-2 text-center text-sm transition-colors focus:bg-taupe-300 focus:outline-none"
          />
        )}

        {pathname !== "/auth/login" ? (
          <Link
            href="/auth/login"
            className="flex w-16 shrink-0 items-center justify-center rounded-lg bg-transparent py-2 text-sm font-medium whitespace-nowrap transition-colors hover:bg-taupe-300"
          >
            로그인
          </Link>
        ) : (
          <Link
            href="/auth/sign"
            className="rounded-lg bg-transparent px-3 py-2 text-sm font-medium transition-colors hover:bg-taupe-300"
          >
            회원가입
          </Link>
        )}
      </div>
    </nav>
  );
}
