"use client";

import Link from "next/link";
import { Button } from "@/components/ui/button";
import { useAuth } from "@/hooks/useAuth";
import { WEB_ROUTES } from "@/constants/routes";
import { Hero } from "@/components/ui/animated-hero";
import { Loader2 } from "lucide-react";

export default function HomePage() {
  const { user, isLoading } = useAuth();

  // Affichage du loading pendant le chargement de l'état d'authentification
  if (isLoading) {
    return (
      <div className="flex items-center justify-center min-h-[60vh]">
        <div className="flex flex-col items-center gap-4">
          <Loader2 className="h-8 w-8 animate-spin text-primary" />
          <p className="text-muted-foreground">Chargement...</p>
        </div>
      </div>
    );
  }

  // Si l'utilisateur est connecté, afficher un message personnalisé
  if (user) {
    return (
      <div className="container mx-auto px-4 py-16">
        <div className="text-center space-y-8">
          <div className="space-y-4">
            <h1 className="text-4xl font-bold tracking-tight sm:text-5xl">
              Bon retour, {user.username} !
            </h1>
            <p className="text-xl text-muted-foreground max-w-2xl mx-auto">
              Prêt à continuer votre parcours sur Sphere ?
            </p>
          </div>

          <div className="flex justify-center gap-4">
            <Link href={WEB_ROUTES.USER_DETAIL(user.id)}>
              <Button size="lg">Voir mon profil</Button>
            </Link>
            {user.role === "ROLE_ADMIN" && (
              <Link href={WEB_ROUTES.USERS}>
                <Button size="lg" variant="outline">
                  Gérer les utilisateurs
                </Button>
              </Link>
            )}
          </div>
        </div>
      </div>
    );
  }

  // Si l'utilisateur n'est pas connecté, afficher le Hero animé
  return <Hero />;
}
