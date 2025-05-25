"use client";

import Link from "next/link";
import { cn } from "@/lib/utils";
import { LucideIcon } from "lucide-react";

interface NavbarLinkProps {
  name: string;
  href: string;
  icon: LucideIcon;
  current: boolean;
}

export function NavbarLink({
  name,
  href,
  icon: Icon,
  current,
}: NavbarLinkProps) {
  return (
    <Link
      href={href}
      className={cn(
        "inline-flex items-center border-b-2 px-1 pt-1 text-sm font-medium transition-colors",
        current
          ? "border-primary text-foreground"
          : "border-transparent text-muted-foreground hover:border-border hover:text-foreground"
      )}
    >
      <Icon className="mr-2 h-4 w-4" />
      {name}
    </Link>
  );
}
