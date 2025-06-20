"use client";

import { useEffect, useState } from "react";
import { classroomService } from "@/services/classroom.service";
import { establishmentService } from "@/services/establishment.service";
import { useAuth } from "@/hooks/useAuth";
import type { ClassroomDto } from "@/dto/classroom.dto";
import type { EstablishmentDto } from "@/dto/establishment.dto";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import {
  Search,
  Users,
  BookOpen,
  Building2,
  GraduationCap,
  MapPin,
  Calendar,
  Loader2,
} from "lucide-react";
import Link from "next/link";

interface ClassroomsSectionProps {
  className?: string;
}

export function ClassroomsSection({ className }: ClassroomsSectionProps) {
  const { user } = useAuth();
  const [classrooms, setClassrooms] = useState<ClassroomDto[]>([]);
  const [establishments, setEstablishments] = useState<EstablishmentDto[]>([]);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState("");
  const [selectedEstablishment, setSelectedEstablishment] = useState<
    string | null
  >(null);

  useEffect(() => {
    const fetchData = async () => {
      try {
        setLoading(true);

        // Déterminer quel service utiliser selon le rôle
        let classroomsData: ClassroomDto[];
        if (user?.role === "ROLE_ADMIN") {
          // Admin : récupère toutes les salles de classe
          classroomsData = await classroomService.getAll();
        } else if (user?.role === "ROLE_TEACHER") {
          // Teacher : récupère seulement ses salles de classe
          classroomsData = await classroomService.getMyClassrooms();
        } else {
          // Autres rôles : récupère toutes les salles de classe (ou vide si pas de permission)
          classroomsData = await classroomService.getAll();
        }

        // Récupérer les établissements (tous les rôles peuvent voir les établissements)
        const establishmentsData = await establishmentService.getAll();

        setClassrooms(classroomsData);
        setEstablishments(establishmentsData);
      } catch (error) {
        console.error("Erreur lors du chargement des données:", error);
      } finally {
        setLoading(false);
      }
    };

    fetchData();
  }, [user?.role]);

  const filteredClassrooms = classrooms.filter((classroom) => {
    const matchesSearch = classroom.className
      .toLowerCase()
      .includes(searchTerm.toLowerCase());
    const matchesEstablishment = selectedEstablishment
      ? classroom.establishmentName === selectedEstablishment
      : true;
    return matchesSearch && matchesEstablishment;
  });

  const getEstablishmentName = (establishmentName: string) => {
    return establishmentName || "Établissement inconnu";
  };

  const getClassLevelColor = (level?: string) => {
    switch (level?.toLowerCase()) {
      case "primaire":
        return "bg-blue-100 text-blue-800 border-blue-200";
      case "collège":
        return "bg-green-100 text-green-800 border-green-200";
      case "lycée":
        return "bg-purple-100 text-purple-800 border-purple-200";
      case "université":
        return "bg-orange-100 text-orange-800 border-orange-200";
      default:
        return "bg-gray-100 text-gray-800 border-gray-200";
    }
  };

  if (loading) {
    return (
      <div
        className={`flex items-center justify-center min-h-[400px] ${className}`}
      >
        <div className="flex items-center space-x-2">
          <Loader2 className="h-6 w-6 animate-spin" />
          <span className="text-lg">Chargement des salles de classe...</span>
        </div>
      </div>
    );
  }

  return (
    <section className={`space-y-8 ${className}`}>
      {/* En-tête avec titre, bouton et statistiques */}
      <div className="text-center space-y-4">
        <div className="flex items-center justify-between">
          <div className="flex-1"></div>
          <div className="flex-1">
            <h2 className="text-3xl font-bold bg-gradient-to-r from-primary to-primary/60 bg-clip-text text-transparent">
              {user?.role === "ROLE_TEACHER" ? "Mes classes" : "Nos classes"}
            </h2>
            <p className="text-muted-foreground text-lg max-w-2xl mx-auto">
              {user?.role === "ROLE_TEACHER"
                ? "Gérez vos espaces d'apprentissage et suivez les progrès de vos étudiants."
                : "Découvrez nos espaces d'apprentissage modernes et équipés pour offrir la meilleure expérience éducative à nos étudiants."}
            </p>
          </div>
          <div className="flex-1 flex justify-end">
            {(user?.role === "ROLE_ADMIN" ||
              user?.role === "ROLE_TEACHER" ||
              user?.role === "ROLE_ESTABLISHMENT") && (
              <a href="/classrooms/create">
                <Button className="gap-2">
                  <BookOpen className="h-4 w-4" />
                  Créer une classe
                </Button>
              </a>
            )}
          </div>
        </div>

        {/* Statistiques */}
        <div className="flex justify-center space-x-8 pt-4">
          <div className="text-center">
            <div className="text-2xl font-bold text-primary">
              {classrooms.length}
            </div>
            <div className="text-sm text-muted-foreground">
              {user?.role === "ROLE_TEACHER"
                ? "Mes salles"
                : "Salles de classe"}
            </div>
          </div>
          <div className="text-center">
            <div className="text-2xl font-bold text-primary">
              {establishments.length}
            </div>
            <div className="text-sm text-muted-foreground">Établissements</div>
          </div>
          <div className="text-center">
            <div className="text-2xl font-bold text-primary">
              {classrooms.reduce(
                (acc, classroom) =>
                  acc + (classroom.studentUsernames?.length || 0),
                0
              )}
            </div>
            <div className="text-sm text-muted-foreground">Étudiants</div>
          </div>
        </div>
      </div>

      {/* Filtres et recherche */}
      <div className="flex flex-col sm:flex-row gap-4 items-center justify-between bg-card border rounded-lg p-4">
        <div className="flex items-center space-x-2 flex-1 max-w-md">
          <Search className="h-4 w-4 text-muted-foreground" />
          <Input
            placeholder="Rechercher une classe..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            className="border-0 focus-visible:ring-0"
          />
        </div>

        <div className="flex items-center space-x-2">
          <Building2 className="h-4 w-4 text-muted-foreground" />
          <select
            value={selectedEstablishment || ""}
            onChange={(e) => setSelectedEstablishment(e.target.value || null)}
            className="px-3 py-2 border rounded-md bg-background text-sm focus:outline-none focus:ring-2 focus:ring-primary"
          >
            <option value="">Tous les établissements</option>
            {establishments.map((establishment) => (
              <option key={establishment.id} value={establishment.name}>
                {establishment.name}
              </option>
            ))}
          </select>
        </div>
      </div>

      {/* Grille des classe */}
      {filteredClassrooms.length === 0 ? (
        <div className="text-center py-12">
          <GraduationCap className="h-12 w-12 text-muted-foreground mx-auto mb-4" />
          <h3 className="text-lg font-semibold mb-2">
            {user?.role === "ROLE_TEACHER"
              ? "Aucune classe assignée"
              : "Aucune classe trouvée"}
          </h3>
          <p className="text-muted-foreground">
            {user?.role === "ROLE_TEACHER"
              ? "Vous n'avez pas encore de classe assignées."
              : "Aucune classe ne correspond à vos critères de recherche."}
          </p>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {filteredClassrooms.map((classroom) => (
            <Link
              key={classroom.id}
              href={`/classrooms/${classroom.id}`}
              className="block group"
            >
              <Card className="group hover:shadow-lg transition-all duration-300 hover:-translate-y-1 border-l-4 border-l-primary cursor-pointer">
                <CardHeader className="pb-3">
                  <div className="flex items-start justify-between">
                    <div className="space-y-1">
                      <CardTitle className="text-lg group-hover:text-primary transition-colors">
                        {classroom.className}
                      </CardTitle>
                      <CardDescription className="flex items-center space-x-1">
                        <Building2 className="h-3 w-3" />
                        <span>
                          {getEstablishmentName(classroom.establishmentName)}
                        </span>
                      </CardDescription>
                    </div>
                    <Badge
                      variant="outline"
                      className={`${getClassLevelColor(
                        classroom.classLevel
                      )} text-xs`}
                    >
                      {classroom.classLevel || "Niveau non défini"}
                    </Badge>
                  </div>
                </CardHeader>

                <CardContent className="space-y-4">
                  {/* Informations détaillées */}
                  <div className="space-y-2">
                    <div className="flex items-center justify-between text-sm">
                      <div className="flex items-center space-x-1 text-muted-foreground">
                        <Users className="h-3 w-3" />
                        <span>Étudiants</span>
                      </div>
                      <span className="font-medium">
                        {classroom.studentUsernames?.length || 0}
                      </span>
                    </div>

                    <div className="flex items-center justify-between text-sm">
                      <div className="flex items-center space-x-1 text-muted-foreground">
                        <BookOpen className="h-3 w-3" />
                        <span>Cours</span>
                      </div>
                      <span className="font-medium">
                        {classroom.courseNames?.length || 0}
                      </span>
                    </div>

                    {classroom.mainTeacherUsername && (
                      <div className="flex items-center justify-between text-sm">
                        <div className="flex items-center space-x-1 text-muted-foreground">
                          <GraduationCap className="h-3 w-3" />
                          <span>Professeur principal</span>
                        </div>
                        <span className="font-medium">
                          {classroom.mainTeacherUsername}
                        </span>
                      </div>
                    )}
                  </div>

                  {/* Actions */}
                  <div className="flex space-x-2 pt-2">
                    <Button size="sm" variant="outline" className="flex-1">
                      <MapPin className="h-3 w-3 mr-1" />
                      Localiser
                    </Button>
                    <Button size="sm" variant="outline" className="flex-1">
                      <Calendar className="h-3 w-3 mr-1" />
                      Planning
                    </Button>
                  </div>
                </CardContent>
              </Card>
            </Link>
          ))}
        </div>
      )}

      {/* Bouton pour voir plus */}
      {filteredClassrooms.length > 0 && (
        <div className="text-center pt-8">
          <Button variant="outline" size="lg">
            {user?.role === "ROLE_TEACHER"
              ? "Gérer mes salles de classe"
              : "Voir toutes les salles de classe"}
          </Button>
        </div>
      )}

      {/* Bouton flottant pour créer une classe */}
      {(user?.role === "ROLE_ADMIN" ||
        user?.role === "ROLE_TEACHER" ||
        user?.role === "ROLE_ESTABLISHMENT") && (
        <div className="fixed bottom-6 right-6 z-50">
          <a href="/classrooms/create">
            <Button
              size="lg"
              className="rounded-full shadow-lg hover:shadow-xl transition-all duration-300 h-14 w-14 p-0"
              variant="default"
            >
              <BookOpen className="h-6 w-6" />
            </Button>
          </a>
        </div>
      )}
    </section>
  );
}
