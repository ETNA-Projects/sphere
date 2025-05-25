"use client";

import { Button } from "@/components/ui/button";
import { Link } from "lucide-react";
import { useAuth } from "@/hooks/useAuth";

export function UserMenu() {
  const { user, logout, isLoading } = useAuth();

  return (
    <div className="flex items-center gap-4">
      <p className="text-sm text-muted-foreground">
        Connecté en tant{" "}
        <span className="font-medium text-foreground">
          {user?.role === "ROLE_ADMIN" ? "qu'administrateur" : "qu'utilisateur"}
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
