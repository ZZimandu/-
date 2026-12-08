"use client";
import { motion } from "motion/react";
import { useEffect } from "react";

export default function PlaceFilter({ onClose }: { onClose: () => void }) {
  useEffect(() => {
    const previous = document.body.style.overflow;
    document.body.style.overflow = "hidden";

    return () => {
      document.body.style.overflow = previous;
    };
  }, []);

  return (
    <motion.div
      initial={{ opacity: 0 }}
      animate={{ opacity: 1 }}
      exit={{ opacity: 0 }}
      onClick={onClose}
      className="fixed inset-0 z-50 flex h-dvh w-dvw items-center justify-center bg-taupe-900/40"
    >
      <motion.div
        initial={{ scale: 0.8, y: 96 }}
        animate={{ scale: 1, y: 0 }}
        exit={{ scale: 0, y: 48 }}
        transition={{ type: "spring", duration: 0.4 }}
        className="h-64 w-3xl rounded-lg bg-taupe-100"
      ></motion.div>
    </motion.div>
  );
}
