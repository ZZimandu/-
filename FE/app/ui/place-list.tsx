"use client";
import { motion, AnimatePresence } from "motion/react";
import { useState } from "react";
import clsx from "clsx";
import Image from "next/image";
import Link from "next/link";
import PlaceForm from "@/app/ui/place-form";
import PlaceFilter from "@/app/ui/place-filter";

export default function PlaceList() {
  const [isFormOpen, setIsFormOpen] = useState(false);
  const [isFilterOpen, setIsFilterOpen] = useState(false);

  const closeForm = () => {
    setIsFormOpen(false);
  };
  const closeFilter = () => {
    setIsFilterOpen(false);
  };

  return (
    <>
      <AnimatePresence>
        {isFormOpen && <PlaceForm onClose={closeForm} />}
        {isFilterOpen && <PlaceFilter onClose={closeFilter} />}
      </AnimatePresence>
      <div className="flex w-full flex-col items-center">
        <div className="sticky top-14 z-20 flex w-full justify-center gap-2 bg-linear-to-b from-taupe-100 from-70% to-transparent py-8">
          <button
            onClick={() => setIsFormOpen(true)}
            className={clsx(
              "shrink-0 cursor-pointer rounded-lg border border-taupe-200 px-3 py-2 font-medium transition-colors",
              isFormOpen ? "bg-taupe-200" : "hover:bg-taupe-200",
            )}
          >
            장소 추가
          </button>
          <button
            onClick={() => setIsFilterOpen(true)}
            className={clsx(
              "shrink-0 cursor-pointer rounded-lg border border-taupe-200 px-3 py-2 font-medium transition-colors",
              isFilterOpen ? "bg-taupe-200" : "hover:bg-taupe-200",
            )}
          >
            필터
          </button>
        </div>

        <div className="mb-96 flex max-w-3xl flex-wrap items-center justify-center gap-x-4 gap-y-8">
          <Place
            href="/places/didy"
            name="카페카페카페카페카페카페카페카페카페카페카페"
            location="부산"
          />
          <Place href="#" name="카페 1" location="인천" />
          <Place href="#" name="음식점" location="서울" />
          <Place href="#" name="카페p" location="카페" />
          <Place href="#" name="레스토랑" location="카페" />
          <Place href="#" name="레스토랑" location="카페" />
          <Place href="#" name="레스토랑" location="카페" />
          <Place href="#" name="레스토랑" location="카페" />
          <Place href="#" name="레스토랑" location="카페" />
          <Place href="#" name="레스토랑" location="카페" />
          <Place href="#" name="레스토랑" location="카페" />
          <Place href="#" name="레스토랑" location="카페" />
          <Place href="#" name="레스토랑" location="카페" />
          <Place href="#" name="레스토랑" location="카페" />
          <Place href="#" name="레스토랑" location="카페" />
          <Place href="#" name="레스토랑" location="카페" />
          <Place href="#" name="레스토랑" location="카페" />
        </div>
      </div>
    </>
  );
}

type PlaceProps = {
  href: string;
  name: string;
  location: string;
};

function Place({ href, name, location }: PlaceProps) {
  return (
    <motion.div
      whileHover={{
        scale: 1.05,
        y: -8,
        boxShadow: "0 25px 50px -12px oklch(86.8% 0.007 39.5)",
      }}
      transition={{ type: "spring", duration: 0.3, bounce: 0.3 }}
      className="flex h-fit w-48 cursor-pointer flex-col overflow-clip rounded-lg border-2 border-taupe-200 bg-taupe-100 shadow-2xl shadow-transparent transition-shadow"
    >
      <Link href={href}>
        <Image src="/placeholder.png" alt="image" height={192} width={192} />
        <div className="flex h-full w-full flex-col px-2 py-1">
          <h3 className="w-full truncate text-lg font-medium">{name}</h3>
          <p className="w-full truncate text-sm">{location}</p>
        </div>
      </Link>
    </motion.div>
  );
}
