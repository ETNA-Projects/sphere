"use client";

import type { UserDto } from "@/dto/user.dto";
import { Badge } from "@/components/ui/badge";
import { cn } from "@/lib/utils";
import { isAdmin, isEstablishment, isStudent, isTeacher } from "@/lib/roles";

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
            : isTeacher(user)
            ? "bg-gradient-to-r from-green-500 to-emerald-500 text-white"
            : isStudent(user)
            ? "bg-gradient-to-r from-blue-500 to-sky-500 text-white"
            : isEstablishment(user)
            ? "bg-gradient-to-r from-orange-500 to-amber-500 text-white"
            : "bg-gradient-to-r from-gray-500 to-gray-700 text-white"
        )}
      >
        {isAdmin
          ? "Admininstrateur"
          : isTeacher(user)
          ? "Enseignant"
          : isStudent(user)
          ? "Étudiant"
          : isEstablishment(user)
          ? "Établissement"
          : "Utilisateur"}
      </Badge>
    </div>
  );
}
