"use client";

import { Button } from "@/components/ui/button";
import { Link } from "lucide-react";
import { useAuth } from "@/hooks/useAuth";
import { isAdmin, isEstablishment, isStudent, isTeacher } from "@/lib/roles";

export function UserMenu() {
  const { user, logout, isLoading } = useAuth();

  return (
    <div className="flex items-center gap-4">
      <p className="text-sm text-muted-foreground">
        Connecté en tant{" "}
        <span className="font-medium text-foreground">
          {isAdmin(user)
            ? "qu'administrateur"
            : isTeacher(user)
            ? "qu'enseignant"
            : isStudent(user)
            ? "qu'étudiant"
            : isEstablishment(user)
            ? "qu'établissement"
            : "qu'utilisateur"}
        </span>
      </p>
      {!isLoading &&
        (user ? (
          <Button variant="outline" onClick={logout}>
            Se déconnecter
          </Button>
        ) : (
          <Link href="/login">
            <Button variant="default">Se connecter</Button>
          </Link>
        ))}
    </div>
  );
}
