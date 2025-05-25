"use client";

import type { UserDto } from "@/dto/user.dto";
import { Badge } from "@/components/ui/badge";
import { cn } from "@/lib/utils";

interface WelcomeTextProps {
  user: UserDto | null;
}

export function WelcomeText({ user }: WelcomeTextProps) {
  if (!user) return null;

  const isAdmin = user.role === "ROLE_ADMIN";

  return (
    <div className="hidden md:flex items-center gap-3">
      <div className="text-sm text-muted-foreground">
        Bienvenue,{" "}
        <span className="font-medium text-foreground">{user.username}</span>
      </div>

      <Badge
        variant={isAdmin ? "default" : "secondary"}
        className={cn(
          "text-xs",
          isAdmin
            ? "bg-gradient-to-r from-purple-500 to-indigo-500 text-white"
            : "bg-gradient-to-r from-green-500 to-emerald-500 text-white"
        )}
      >
        {isAdmin ? "Admininstrateur" : "Utilisateur"}
      </Badge>
    </div>
  );
}
