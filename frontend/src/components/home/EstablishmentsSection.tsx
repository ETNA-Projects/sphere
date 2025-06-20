"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { establishmentService } from "@/services/establishment.service";
import { classroomService } from "@/services/classroom.service";
import type { EstablishmentDto } from "@/dto/establishment.dto";
import type { ClassroomDto } from "@/dto/classroom.dto";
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
  Building2,
  MapPin,
  Calendar,
  Loader2,
  ArrowRight,
  Star,
  TrendingUp,
  Award,
  Globe,
  Phone,
  Eye,
} from "lucide-react";
import { WEB_ROUTES } from "@/constants/routes";

interface EstablishmentsSectionProps {
  className?: string;
  maxDisplay?: number;
}

export function EstablishmentsSection({
  className,
  maxDisplay = 4,
}: EstablishmentsSectionProps) {
  const [establishments, setEstablishments] = useState<EstablishmentDto[]>([]);
  const [classrooms, setClassrooms] = useState<ClassroomDto[]>([]);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState("");
  const [showAll, setShowAll] = useState(false);

  useEffect(() => {
    const fetchData = async () => {
      try {
        setLoading(true);
        const [establishmentsData, classroomsData] = await Promise.all([
          establishmentService.getAll(),
          classroomService.getAll(),
        ]);
        setEstablishments(establishmentsData);
        setClassrooms(classroomsData);
      } catch (error) {
        console.error("Erreur lors du chargement des établissements:", error);
      } finally {
        setLoading(false);
      }
    };

    fetchData();
  }, []);

  const filteredEstablishments = establishments.filter((establishment) => {
    return (
      establishment.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
      establishment.type?.toLowerCase().includes(searchTerm.toLowerCase())
    );
  });

  const displayedEstablishments = showAll
    ? filteredEstablishments
    : filteredEstablishments.slice(0, maxDisplay);

  const getEstablishmentStats = (establishmentId: number) => {
    const establishmentClassrooms = classrooms.filter(
      (classroom) => classroom.establishmentId === establishmentId
    );

    const totalStudents = establishmentClassrooms.reduce(
      (acc, classroom) => acc + (classroom.studentIds?.length || 0),
      0
    );

    const totalCourses = establishmentClassrooms.reduce(
      (acc, classroom) => acc + (classroom.courseIds?.length || 0),
      0
    );

    return {
      classrooms: establishmentClassrooms.length,
      students: totalStudents,
      courses: totalCourses,
    };
  };

  const getEstablishmentTypeColor = (type?: string) => {
    switch (type?.toLowerCase()) {
      case "école":
        return "bg-blue-100 text-blue-800 border-blue-200";
      case "collège":
        return "bg-green-100 text-green-800 border-green-200";
      case "lycée":
        return "bg-purple-100 text-purple-800 border-purple-200";
      case "université":
        return "bg-orange-100 text-orange-800 border-orange-200";
      case "institut":
        return "bg-red-100 text-red-800 border-red-200";
      default:
        return "bg-gray-100 text-gray-800 border-gray-200";
    }
  };

  if (loading) {
    return (
      <div
        className={`flex items-center justify-center min-h-[300px] ${className}`}
      >
        <div className="flex items-center space-x-2">
          <Loader2 className="h-6 w-6 animate-spin" />
          <span className="text-lg">Chargement des établissements...</span>
        </div>
      </div>
    );
  }

  return (
    <section className={`space-y-6 ${className}`}>
      {/* En-tête avec titre et statistiques */}
      <div className="text-center space-y-4">
        <h2 className="text-2xl font-bold bg-gradient-to-r from-primary to-primary/60 bg-clip-text text-transparent">
          Nos Établissements
        </h2>
        <p className="text-muted-foreground max-w-2xl mx-auto">
          Découvrez notre réseau d'établissements d'excellence, dédiés à
          l'éducation et à la formation de qualité.
        </p>

        {/* Statistiques */}
        <div className="flex justify-center space-x-6 pt-4">
          <div className="text-center">
            <div className="text-xl font-bold text-primary">
              {establishments.length}
            </div>
            <div className="text-sm text-muted-foreground">Établissements</div>
          </div>
          <div className="text-center">
            <div className="text-xl font-bold text-primary">
              {classrooms.length}
            </div>
            <div className="text-sm text-muted-foreground">
              Salles de classe
            </div>
          </div>
          <div className="text-center">
            <div className="text-xl font-bold text-primary">
              {classrooms.reduce(
                (acc, classroom) => acc + (classroom.studentIds?.length || 0),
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
            placeholder="Rechercher un établissement..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            className="border-0 focus-visible:ring-0"
          />
        </div>

        <div className="flex items-center space-x-2">
          <Building2 className="h-4 w-4 text-muted-foreground" />
          <span className="text-sm text-muted-foreground">
            {filteredEstablishments.length} établissement(s) trouvé(s)
          </span>
        </div>
      </div>

      {/* Grille des établissements */}
      {displayedEstablishments.length === 0 ? (
        <div className="text-center py-12">
          <Building2 className="h-12 w-12 text-muted-foreground mx-auto mb-4" />
          <h3 className="text-lg font-semibold mb-2">
            Aucun établissement trouvé
          </h3>
          <p className="text-muted-foreground">
            Aucun établissement ne correspond à vos critères de recherche.
          </p>
        </div>
      ) : (
        <>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            {displayedEstablishments.map((establishment) => {
              const stats = getEstablishmentStats(establishment.id);

              return (
                <Link
                  key={establishment.id}
                  href={WEB_ROUTES.ESTABLISHMENTS.DETAIL(establishment.id)}
                  className="block"
                >
                  <Card className="group hover:shadow-lg transition-all duration-300 hover:-translate-y-1 border-l-4 border-l-blue-500 cursor-pointer">
                    <CardHeader className="pb-3">
                      <div className="flex items-start justify-between">
                        <div className="space-y-1">
                          <CardTitle className="text-lg group-hover:text-blue-600 transition-colors">
                            {establishment.name}
                          </CardTitle>
                          <CardDescription className="flex items-center space-x-1">
                            <Building2 className="h-3 w-3" />
                            <span>
                              {establishment.type || "Type non défini"}
                            </span>
                          </CardDescription>
                        </div>
                        <Badge
                          variant="outline"
                          className={`${getEstablishmentTypeColor(
                            establishment.type
                          )} text-xs`}
                        >
                          <Award className="h-3 w-3 mr-1" />
                          {establishment.type || "Établissement"}
                        </Badge>
                      </div>
                    </CardHeader>

                    <CardContent className="space-y-4">
                      {/* Adresse */}
                      {establishment.address && (
                        <div className="flex items-start space-x-2 text-sm text-muted-foreground">
                          <MapPin className="h-4 w-4 mt-0.5 flex-shrink-0" />
                          <span className="line-clamp-2">
                            {establishment.address.street},{" "}
                            {establishment.address.city}
                          </span>
                        </div>
                      )}

                      {/* Statistiques de l'établissement */}
                      <div className="grid grid-cols-3 gap-4 py-3 bg-muted/30 rounded-lg">
                        <div className="text-center">
                          <div className="text-lg font-bold text-primary">
                            {stats.classrooms}
                          </div>
                          <div className="text-xs text-muted-foreground">
                            Salles
                          </div>
                        </div>
                        <div className="text-center">
                          <div className="text-lg font-bold text-primary">
                            {stats.students}
                          </div>
                          <div className="text-xs text-muted-foreground">
                            Étudiants
                          </div>
                        </div>
                        <div className="text-center">
                          <div className="text-lg font-bold text-primary">
                            {stats.courses}
                          </div>
                          <div className="text-xs text-muted-foreground">
                            Cours
                          </div>
                        </div>
                      </div>

                      {/* Gestionnaires */}
                      {establishment.managerIds &&
                        establishment.managerIds.length > 0 && (
                          <div className="flex items-center space-x-1 text-sm text-muted-foreground">
                            <Users className="h-3 w-3" />
                            <span>
                              {establishment.managerIds.length} gestionnaire(s)
                            </span>
                          </div>
                        )}

                      {/* Actions */}
                      <div className="flex space-x-2 pt-2">
                        <Button size="sm" variant="outline" className="flex-1">
                          <Eye className="h-3 w-3 mr-1" />
                          Voir détails
                        </Button>
                        <Button size="sm" variant="outline" className="flex-1">
                          <Phone className="h-3 w-3 mr-1" />
                          Contacter
                        </Button>
                      </div>
                    </CardContent>
                  </Card>
                </Link>
              );
            })}
          </div>

          {/* Bouton pour voir plus/moins */}
          {filteredEstablishments.length > maxDisplay && (
            <div className="text-center pt-6">
              <Button
                variant="outline"
                size="lg"
                onClick={() => setShowAll(!showAll)}
                className="gap-2"
              >
                {showAll ? (
                  <>
                    Voir moins
                    <TrendingUp className="h-4 w-4" />
                  </>
                ) : (
                  <>
                    Voir tous les établissements (
                    {filteredEstablishments.length})
                    <ArrowRight className="h-4 w-4" />
                  </>
                )}
              </Button>
            </div>
          )}
        </>
      )}
    </section>
  );
}
