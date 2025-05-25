"use client";

import Link from "next/link";
import { Button } from "@/components/ui/button";
import { useAuth } from "@/hooks/useAuth";
import type { UserDto } from "@/dto/user.dto";
import { LogIn, UserPlus, LogOut } from "lucide-react";

interface UserActionsProps {
  user: UserDto | null;
}

export function UserActions({ user }: UserActionsProps) {
  const { logout } = useAuth();

  if (user) {
    return (
      <Button variant="outline" size="sm" onClick={logout}>
        <LogOut className="mr-2 h-4 w-4" />
        Se déconnecter
      </Button>
    );
  }

  return (
    <div className="flex items-center space-x-2">
      <Link href="/login">
        <Button variant="ghost" size="sm">
          <LogIn className="mr-2 h-4 w-4" />
          Se connecter
        </Button>
      </Link>
      <Link href="/register">
        <Button size="sm">
          <UserPlus className="mr-2 h-4 w-4" />
          S'inscrire
        </Button>
      </Link>
    </div>
  );
}
