"use client";

import Link from "next/link";
import { cn } from "@/lib/utils";
import { User, Users, FileText, HelpCircle, NotebookPen } from "lucide-react";
import { isAdmin } from "@/lib/roles";
import { WEB_ROUTES } from "@/constants/routes";
import type { UserDto } from "@/dto/user.dto";

interface NavTabsProps {
  user: UserDto;
  pathname: string;
}

export function NavTabs({ user, pathname }: NavTabsProps) {
  const navigation = [
    {
      name: "Mon Profil",
      href: WEB_ROUTES.USER_DETAIL(user.id),
      icon: User,
      current: pathname === WEB_ROUTES.USER_DETAIL(user.id),
      show: true,
    },
    {
      name: "Utilisateurs",
      href: WEB_ROUTES.USERS,
      icon: Users,
      current: pathname === WEB_ROUTES.USERS,
      show: true,
    },
    {
      name: "Résumé",
      href: WEB_ROUTES.RESUME,
      icon: FileText,
      current: pathname === WEB_ROUTES.RESUME,
      show: true,
    },
    {
      name: "Quiz",
      href: WEB_ROUTES.QUIZ,
      icon: HelpCircle,
      current: pathname === WEB_ROUTES.QUIZ,
      show: true,
    },
    {
      name: "Exercice",
      href: WEB_ROUTES.EXERCISE,
      icon: NotebookPen,
      current: pathname === WEB_ROUTES.EXERCISE,
      show: true,
    },
  ];

  return (
    <div className="hidden sm:flex space-x-8">
      {navigation
        .filter((item) => item.show)
        .map((item) => {
          const Icon = item.icon;
          return (
            <Link
              key={item.name}
              href={item.href}
              className={cn(
                "inline-flex items-center border-b-2 px-1 pt-1 text-sm font-medium transition-colors",
                item.current
                  ? "border-primary text-foreground"
                  : "border-transparent text-muted-foreground hover:border-border hover:text-foreground"
              )}
            >
              <Icon className="mr-2 h-4 w-4" />
              {item.name}
            </Link>
          );
        })}
    </div>
  );
}
