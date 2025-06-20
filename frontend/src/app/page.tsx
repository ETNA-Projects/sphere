"use client";

import Link from "next/link";
import { Button } from "@/components/ui/button";
import { useAuth } from "@/hooks/useAuth";
import { WEB_ROUTES } from "@/constants/routes";
import { Hero } from "@/components/ui/animated-hero";
import { ClassroomsSection } from "@/components/home/ClassroomsSection";
import { CoursesSection } from "@/components/home/CoursesSection";
import { EstablishmentsSection } from "@/components/home/EstablishmentsSection";
import {
  Loader2,
  GraduationCap,
  Users,
  Building2,
  BookOpen,
  TrendingUp,
  Calendar,
  BarChart3,
} from "lucide-react";
import { isAdmin, isTeacher, isEstablishment } from "@/lib/roles";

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

  // Si l'utilisateur n'est pas connecté, afficher le Hero animé
  if (!user) {
    return <Hero />;
  }

  // Si l'utilisateur est connecté, afficher le dashboard personnalisé
  return (
    <div className="min-h-screen bg-gradient-to-br from-background via-background to-muted/20">
      {/* Header avec informations utilisateur */}
      <div className="bg-card/50 backdrop-blur-sm border-b">
        <div className="container mx-auto px-4 py-8">
          <div className="flex flex-col lg:flex-row items-start lg:items-center justify-between gap-6">
            <div className="space-y-2">
              <div className="flex items-center gap-3">
                <div className="p-2 bg-primary/10 rounded-full">
                  <GraduationCap className="h-6 w-6 text-primary" />
                </div>
                <div>
                  <h1 className="text-3xl font-bold tracking-tight">
                    Bon retour, {user.username} !
                  </h1>
                  <p className="text-muted-foreground">
                    {isAdmin(user) && "Administrateur"}
                    {isTeacher(user) && "Enseignant"}
                    {isEstablishment(user) && "Gestionnaire d'établissement"}
                    {user.role === "ROLE_STUDENT" && "Étudiant"}
                  </p>
                </div>
              </div>
            </div>

            <div className="flex flex-wrap gap-3">
              <Link href={WEB_ROUTES.USER_DETAIL(user.id)}>
                <Button variant="outline" className="gap-2">
                  <Users className="h-4 w-4" />
                  Mon profil
                </Button>
              </Link>
              {isAdmin(user) && (
                <Link href={WEB_ROUTES.USERS}>
                  <Button variant="outline" className="gap-2">
                    <BarChart3 className="h-4 w-4" />
                    Gérer les utilisateurs
                  </Button>
                </Link>
              )}
            </div>
          </div>
        </div>
      </div>

      {/* Contenu principal */}
      <div className="container mx-auto px-4 py-8">
        {/* Message de bienvenue personnalisé selon le rôle */}
        <div className="bg-gradient-to-r from-primary/5 to-primary/10 border border-primary/20 rounded-xl p-6 mb-12">
          <div className="flex items-start gap-4">
            <div className="p-3 bg-primary/10 rounded-full">
              <Calendar className="h-6 w-6 text-primary" />
            </div>
            <div className="space-y-2">
              <h2 className="text-xl font-semibold text-primary">
                {isAdmin(user) && "Tableau de bord administrateur"}
                {isTeacher(user) && "Vos salles de classe"}
                {isEstablishment(user) && "Gestion de votre établissement"}
                {user.role === "ROLE_STUDENT" && "Votre espace d'apprentissage"}
              </h2>
              <p className="text-muted-foreground">
                {isAdmin(user) &&
                  "Gérez l'ensemble de la plateforme, surveillez les performances et assurez le bon fonctionnement du système éducatif."}
                {isTeacher(user) &&
                  "Accédez à vos salles de classe, gérez vos cours et suivez la progression de vos étudiants."}
                {isEstablishment(user) &&
                  "Supervisez les salles de classe de votre établissement et coordonnez les activités éducatives."}
                {user.role === "ROLE_STUDENT" &&
                  "Découvrez vos salles de classe, accédez à vos cours et suivez votre progression académique."}
              </p>
            </div>
          </div>
        </div>

        {/* Section des établissements (pour admins et gestionnaires d'établissement) */}
        {(isAdmin(user) || isEstablishment(user)) && (
          <div className="relative">
            <EstablishmentsSection className="mb-16" maxDisplay={3} />
            <div className="absolute top-4 right-4">
              <Link href={WEB_ROUTES.ESTABLISHMENTS.CREATE}>
                <Button size="sm" className="gap-2">
                  <Building2 className="h-4 w-4" />
                  Nouvel établissement
                </Button>
              </Link>
            </div>
          </div>
        )}

        {/* Section des salles de classe (pour enseignants et établissements) */}
        {(isTeacher(user) || isEstablishment(user) || isAdmin(user)) && (
          <ClassroomsSection className="mb-16" />
        )}

        {/* Section des cours (pour tous les rôles) */}
        <CoursesSection className="mb-16" maxDisplay={4} />

        {/* Actions rapides selon le rôle */}
        <div className="bg-card border rounded-xl p-6">
          <h3 className="text-lg font-semibold mb-4">Actions rapides</h3>
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
            {isAdmin(user) && (
              <>
                <Link href={WEB_ROUTES.USERS}>
                  <Button
                    variant="outline"
                    className="w-full justify-start gap-2 h-12"
                  >
                    <Users className="h-4 w-4" />
                    Gérer les utilisateurs
                  </Button>
                </Link>
                <Link href={WEB_ROUTES.ESTABLISHMENTS.CREATE}>
                  <Button
                    variant="outline"
                    className="w-full justify-start gap-2 h-12"
                  >
                    <Building2 className="h-4 w-4" />
                    Créer un établissement
                  </Button>
                </Link>
                <Button
                  variant="outline"
                  className="w-full justify-start gap-2 h-12"
                >
                  <BarChart3 className="h-4 w-4" />
                  Statistiques
                </Button>
              </>
            )}

            {isEstablishment(user) && (
              <>
                <Link href={WEB_ROUTES.ESTABLISHMENTS.CREATE}>
                  <Button
                    variant="outline"
                    className="w-full justify-start gap-2 h-12"
                  >
                    <Building2 className="h-4 w-4" />
                    Créer un établissement
                  </Button>
                </Link>
                <Button
                  variant="outline"
                  className="w-full justify-start gap-2 h-12"
                >
                  <BookOpen className="h-4 w-4" />
                  Créer un cours
                </Button>
                <Button
                  variant="outline"
                  className="w-full justify-start gap-2 h-12"
                >
                  <Calendar className="h-4 w-4" />
                  Planifier une activité
                </Button>
              </>
            )}

            {isTeacher(user) && (
              <>
                <Button
                  variant="outline"
                  className="w-full justify-start gap-2 h-12"
                >
                  <BookOpen className="h-4 w-4" />
                  Créer un cours
                </Button>
                <Button
                  variant="outline"
                  className="w-full justify-start gap-2 h-12"
                >
                  <Calendar className="h-4 w-4" />
                  Planifier une activité
                </Button>
                <Button
                  variant="outline"
                  className="w-full justify-start gap-2 h-12"
                >
                  <Users className="h-4 w-4" />
                  Mes classes
                </Button>
              </>
            )}

            {user.role === "ROLE_STUDENT" && (
              <>
                <Button
                  variant="outline"
                  className="w-full justify-start gap-2 h-12"
                >
                  <BookOpen className="h-4 w-4" />
                  Mes cours
                </Button>
                <Button
                  variant="outline"
                  className="w-full justify-start gap-2 h-12"
                >
                  <Calendar className="h-4 w-4" />
                  Mon planning
                </Button>
                <Button
                  variant="outline"
                  className="w-full justify-start gap-2 h-12"
                >
                  <TrendingUp className="h-4 w-4" />
                  Ma progression
                </Button>
              </>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
