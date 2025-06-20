"use client";

import { useEffect, useState } from "react";
import { courseService } from "@/services/course.service";
import { establishmentService } from "@/services/establishment.service";
import type { CourseDto } from "@/dto/course.dto";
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
  Clock,
  Calendar,
  Loader2,
  ArrowRight,
  Star,
  TrendingUp,
  Plus,
} from "lucide-react";
import Link from "next/link";
import { WEB_ROUTES } from "@/constants/routes";

interface CoursesSectionProps {
  className?: string;
  maxDisplay?: number;
}

export function CoursesSection({
  className,
  maxDisplay = 6,
}: CoursesSectionProps) {
  const [courses, setCourses] = useState<CourseDto[]>([]);
  const [establishments, setEstablishments] = useState<EstablishmentDto[]>([]);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState("");
  const [selectedEstablishment, setSelectedEstablishment] = useState<
    string | null
  >(null);
  const [showAll, setShowAll] = useState(false);

  useEffect(() => {
    const fetchData = async () => {
      try {
        setLoading(true);
        const [coursesData, establishmentsData] = await Promise.all([
          courseService.getAll(),
          establishmentService.getAll(),
        ]);
        setCourses(coursesData);
        setEstablishments(establishmentsData);
      } catch (error) {
        console.error("Erreur lors du chargement des cours:", error);
      } finally {
        setLoading(false);
      }
    };

    fetchData();
  }, []);

  const filteredCourses = courses.filter((course) => {
    const matchesSearch =
      course.courseName.toLowerCase().includes(searchTerm.toLowerCase()) ||
      course.classroomName?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      course.teacherUsername?.toLowerCase().includes(searchTerm.toLowerCase());
    const matchesEstablishment = selectedEstablishment
      ? course.classroomName === selectedEstablishment
      : true;
    return matchesSearch && matchesEstablishment;
  });

  const displayedCourses = showAll
    ? filteredCourses
    : filteredCourses.slice(0, maxDisplay);

  const getEstablishmentName = (classroomName: string) => {
    // Pour l'instant, on retourne le nom de la classe
    // TODO: Si on a besoin de l'établissement, il faudrait l'ajouter dans le DTO
    return classroomName || "Classe inconnue";
  };

  const getDifficultyColor = (difficulty?: string) => {
    switch (difficulty?.toLowerCase()) {
      case "débutant":
        return "bg-green-100 text-green-800 border-green-200";
      case "intermédiaire":
        return "bg-yellow-100 text-yellow-800 border-yellow-200";
      case "avancé":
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
          <span className="text-lg">Chargement des cours...</span>
        </div>
      </div>
    );
  }

  return (
    <section className={`space-y-6 ${className}`}>
      {/* En-tête avec titre et statistiques */}
      <div className="text-center space-y-4">
        <div className="flex items-center justify-between">
          <div className="flex-1"></div>
          <div className="flex-1">
            <h2 className="text-2xl font-bold bg-gradient-to-r from-primary to-primary/60 bg-clip-text text-transparent">
              Nos Cours
            </h2>
            <p className="text-muted-foreground max-w-2xl mx-auto">
              Découvrez notre catalogue de cours variés et de qualité, conçus
              pour répondre aux besoins de tous les apprenants.
            </p>
          </div>
          <div className="flex-1 flex justify-end">
            <Link href={WEB_ROUTES.COURSES.CREATE}>
              <Button className="gap-2">
                <Plus className="h-4 w-4" />
                Créer un cours
              </Button>
            </Link>
          </div>
        </div>

        {/* Statistiques */}
        <div className="flex justify-center space-x-6 pt-4">
          <div className="text-center">
            <div className="text-xl font-bold text-primary">
              {courses.length}
            </div>
            <div className="text-sm text-muted-foreground">
              Cours disponibles
            </div>
          </div>
          <div className="text-center">
            <div className="text-xl font-bold text-primary">
              {establishments.length}
            </div>
            <div className="text-sm text-muted-foreground">Établissements</div>
          </div>
          <div className="text-center">
            <div className="text-xl font-bold text-primary">
              {courses.length}
            </div>
            <div className="text-sm text-muted-foreground">Classes actives</div>
          </div>
        </div>
      </div>

      {/* Filtres et recherche */}
      <div className="flex flex-col sm:flex-row gap-4 items-center justify-between bg-card border rounded-lg p-4">
        <div className="flex items-center space-x-2 flex-1 max-w-md">
          <Search className="h-4 w-4 text-muted-foreground" />
          <Input
            placeholder="Rechercher un cours..."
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
            <option value="">Toutes les classes</option>
            {establishments.map((establishment) => (
              <option key={establishment.id} value={establishment.name}>
                {establishment.name}
              </option>
            ))}
          </select>
        </div>
      </div>

      {/* Grille des cours */}
      {displayedCourses.length === 0 ? (
        <div className="text-center py-12">
          <BookOpen className="h-12 w-12 text-muted-foreground mx-auto mb-4" />
          <h3 className="text-lg font-semibold mb-2">Aucun cours trouvé</h3>
          <p className="text-muted-foreground">
            Aucun cours ne correspond à vos critères de recherche.
          </p>
        </div>
      ) : (
        <>
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {displayedCourses.map((course) => (
              <Card
                key={course.id}
                className="group hover:shadow-lg transition-all duration-300 hover:-translate-y-1 border-l-4 border-l-green-500"
              >
                <CardHeader className="pb-3">
                  <div className="flex items-start justify-between">
                    <div className="space-y-1">
                      <CardTitle className="text-lg group-hover:text-green-600 transition-colors line-clamp-2">
                        {course.courseName}
                      </CardTitle>
                      <CardDescription className="flex items-center space-x-1">
                        <Building2 className="h-3 w-3" />
                        <span className="line-clamp-1">
                          {getEstablishmentName(course.classroomName)}
                        </span>
                      </CardDescription>
                    </div>
                    <Badge
                      variant="outline"
                      className="bg-green-50 text-green-700 border-green-200 text-xs"
                    >
                      <Star className="h-3 w-3 mr-1" />
                      Cours
                    </Badge>
                  </div>
                </CardHeader>

                <CardContent className="space-y-4">
                  {/* Informations détaillées */}
                  <div className="space-y-2">
                    <div className="flex items-center justify-between text-sm">
                      <div className="flex items-center space-x-1 text-muted-foreground">
                        <GraduationCap className="h-3 w-3" />
                        <span>Enseignant</span>
                      </div>
                      <span className="font-medium">
                        {course.teacherUsername || "Non assigné"}
                      </span>
                    </div>

                    <div className="flex items-center justify-between text-sm">
                      <div className="flex items-center space-x-1 text-muted-foreground">
                        <BookOpen className="h-3 w-3" />
                        <span>Classe</span>
                      </div>
                      <span className="font-medium">
                        {course.classroomName}
                      </span>
                    </div>
                  </div>

                  {/* Actions */}
                  <div className="flex space-x-2 pt-2">
                    <Link
                      href={WEB_ROUTES.COURSES.DETAIL(course.id)}
                      className="flex-1"
                    >
                      <Button size="sm" variant="outline" className="w-full">
                        <BookOpen className="h-3 w-3 mr-1" />
                        Détails
                      </Button>
                    </Link>
                    <Button size="sm" variant="outline" className="flex-1">
                      <Calendar className="h-3 w-3 mr-1" />
                      S'inscrire
                    </Button>
                  </div>
                </CardContent>
              </Card>
            ))}
          </div>

          {/* Bouton pour voir plus/moins */}
          {filteredCourses.length > maxDisplay && (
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
                    Voir tous les cours ({filteredCourses.length})
                    <ArrowRight className="h-4 w-4" />
                  </>
                )}
              </Button>
            </div>
          )}
        </>
      )}

      {/* Bouton flottant pour créer un cours */}
      <div className="fixed bottom-6 right-6 z-50">
        <Link href={WEB_ROUTES.COURSES.CREATE}>
          <Button
            size="lg"
            className="rounded-full shadow-lg hover:shadow-xl transition-all duration-300 h-14 w-14 p-0"
          >
            <Plus className="h-6 w-6" />
          </Button>
        </Link>
      </div>
    </section>
  );
}
