"use client";

import React, { useState, useEffect } from "react";
import { useParams, useRouter } from "next/navigation";
import { useForm, Controller } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import { classroomService } from "../../../../services/classroom.service";
import { establishmentService } from "../../../../services/establishment.service";
import { userService } from "../../../../services/user.service";
import { courseService } from "../../../../services/course.service";
import { Button } from "../../../../components/ui/button";
import { Input } from "../../../../components/ui/input";
import { Label } from "../../../../components/ui/label";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "../../../../components/ui/select";
import { Badge } from "../../../../components/ui/badge";
import { toast } from "sonner";
import {
  BookOpen,
  Edit,
  Save,
  X,
  ArrowLeft,
  Loader2,
  Users,
  GraduationCap,
  Building,
  Calendar,
  MapPin,
  UserPlus,
  BookPlus,
  Trash2,
  CheckCircle,
  Clock,
  Award,
  FileText,
  Settings,
  Eye,
  AlertCircle,
  Plus,
  Mail,
  Phone,
  Globe,
  Target,
} from "lucide-react";
import Link from "next/link";
import { WEB_ROUTES } from "../../../../constants/routes";
import type {
  ClassroomDto,
  UpdateClassroomRequest,
} from "../../../../dto/classroom.dto";
import type { EstablishmentDto } from "../../../../dto/establishment.dto";
import type { UserDto } from "../../../../dto/user.dto";
import type { UserFullDto } from "../../../../dto/userFull.dto";
import type { CourseDto } from "../../../../dto/course.dto";
import { useAuth } from "../../../../hooks/useAuth";

// Schéma de validation pour la mise à jour de la classe
const classroomUpdateSchema = z.object({
  className: z
    .string()
    .min(3, "Le nom de la classe doit contenir au moins 3 caractères"),
  establishmentId: z.string().min(1, "Veuillez sélectionner un établissement"),
  mainTeacherId: z.string().optional(),
  classLevel: z.string().min(1, "Veuillez sélectionner un niveau"),
});

type ClassroomUpdateFormData = z.infer<typeof classroomUpdateSchema>;

const CLASS_LEVELS = [
  // Collège
  { value: "SIXIEME", label: "6e" },
  { value: "CINQUIEME", label: "5e" },
  { value: "QUATRIEME", label: "4e" },
  { value: "TROISIEME", label: "3e" },

  // Lycée général/technologique
  { value: "SECONDE", label: "2nde" },
  { value: "PREMIERE", label: "1re" },
  { value: "TERMINALE", label: "Terminale" },

  // Lycée professionnel
  { value: "CAP1", label: "CAP 1ère année" },
  { value: "CAP2", label: "CAP 2e année" },
  { value: "BAC_PRO1", label: "Bac Pro 1ère année" },
  { value: "BAC_PRO2", label: "Bac Pro 2e année" },
  { value: "BAC_PRO3", label: "Bac Pro Terminale" },

  // BTS / IUT
  { value: "BTS1", label: "BTS 1ère année" },
  { value: "BTS2", label: "BTS 2e année" },
  { value: "BUT1", label: "BUT 1ère année" },
  { value: "BUT2", label: "BUT 2e année" },
  { value: "BUT3", label: "BUT 3e année" },

  // Autre
  { value: "AUTRE", label: "Autre" },
];

export default function ClassroomDetailPage() {
  const params = useParams();
  const router = useRouter();
  const { user } = useAuth() as { user: UserDto };
  const classroomId = params.id as string;

  const [classroom, setClassroom] = useState<ClassroomDto | null>(null);
  const [establishments, setEstablishments] = useState<EstablishmentDto[]>([]);
  const [teachers, setTeachers] = useState<UserDto[]>([]);
  const [students, setStudents] = useState<UserFullDto[]>([]);
  const [courses, setCourses] = useState<CourseDto[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [isEditing, setIsEditing] = useState(false);
  const [isSaving, setIsSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const {
    register,
    handleSubmit,
    formState: { errors },
    setValue,
    watch,
    reset,
    control,
  } = useForm<ClassroomUpdateFormData>({
    resolver: zodResolver(classroomUpdateSchema),
    defaultValues: {
      className: "",
      establishmentId: "",
      mainTeacherId: "",
      classLevel: "",
    },
  });

  const watchedValues = watch();

  // Charger les données de la classe et les données connexes
  useEffect(() => {
    const loadClassroomData = async () => {
      try {
        setIsLoading(true);
        const [classroomData, establishmentsData, teachersData, coursesData] =
          await Promise.all([
            classroomService.getById(Number(classroomId)),
            establishmentService.getAll(),
            userService.getAll(), // On filtre les professeurs après
            courseService.getAll(),
          ]);

        setClassroom(classroomData);
        setEstablishments(establishmentsData);
        setTeachers(teachersData.filter((u) => u.role === "ROLE_TEACHER"));

        // Filtrer les cours pour cette classe
        const classroomCourses = coursesData.filter(
          (c) => c.classroomName === classroomData.className
        );
        setCourses(classroomCourses);

        // Trouver l'établissement correspondant pour récupérer les étudiants
        const matchingEstablishment = establishmentsData.find(
          (e) => e.name === classroomData.establishmentName
        );

        if (matchingEstablishment) {
          const studentsData = await userService.getUsersByClassroom(
            Number(classroomId)
          );
          setStudents(studentsData);
        }

        // Trouver l'ID de l'établissement correspondant au nom
        const establishmentId = matchingEstablishment
          ? matchingEstablishment.id.toString()
          : "";

        // Trouver l'ID du professeur principal
        const mainTeacher = teachersData.find(
          (t) => t.username === classroomData.mainTeacherUsername
        );
        const mainTeacherId = mainTeacher ? mainTeacher.id.toString() : "";

        // Pré-remplir le formulaire
        reset({
          className: classroomData.className,
          establishmentId,
          mainTeacherId,
          classLevel: classroomData.classLevel || "",
        });
      } catch (error: any) {
        console.error("Erreur lors du chargement:", error);
        setError(error.message || "Erreur lors du chargement de la classe");
      } finally {
        setIsLoading(false);
      }
    };

    if (classroomId) {
      loadClassroomData();
    }
  }, [classroomId, reset]);

  const handleEdit = () => {
    setIsEditing(true);
  };

  const handleCancel = () => {
    setIsEditing(false);
    // Restaurer les valeurs originales
    if (classroom) {
      const matchingEstablishment = establishments.find(
        (e) => e.name === classroom.establishmentName
      );
      const mainTeacher = teachers.find(
        (t) => t.username === classroom.mainTeacherUsername
      );

      reset({
        className: classroom.className,
        establishmentId: matchingEstablishment
          ? matchingEstablishment.id.toString()
          : "",
        mainTeacherId: mainTeacher ? mainTeacher.id.toString() : "",
        classLevel: classroom.classLevel || "",
      });
    }
  };

  const handleSave = async (data: ClassroomUpdateFormData) => {
    setIsSaving(true);
    try {
      const updateData: UpdateClassroomRequest = {
        className: data.className,
        establishmentId: Number(data.establishmentId),
        classLevel: data.classLevel,
        mainTeacherId: data.mainTeacherId
          ? Number(data.mainTeacherId)
          : undefined,
      };

      const updatedClassroom = await classroomService.update(
        Number(classroomId),
        updateData
      );
      setClassroom(updatedClassroom);

      toast.success("Classe mise à jour avec succès !", {
        description: `${data.className} a été modifiée.`,
      });

      setIsEditing(false);
    } catch (error: any) {
      console.error("Erreur lors de la mise à jour:", error);
      toast.error("Erreur lors de la mise à jour", {
        description:
          error.message ||
          "Une erreur est survenue lors de la mise à jour de la classe.",
      });
    } finally {
      setIsSaving(false);
    }
  };

  const handleDelete = async () => {
    if (
      !confirm(
        "Êtes-vous sûr de vouloir supprimer cette classe ? Cette action est irréversible."
      )
    ) {
      return;
    }

    try {
      await classroomService.delete(Number(classroomId));
      toast.success("Classe supprimée avec succès !");
      router.push(WEB_ROUTES.HOME);
    } catch (error: any) {
      console.error("Erreur lors de la suppression:", error);
      toast.error("Erreur lors de la suppression", {
        description:
          error.message ||
          "Une erreur est survenue lors de la suppression de la classe.",
      });
    }
  };

  const canEdit =
    user?.role === "ROLE_ADMIN" ||
    user?.role === "ROLE_ESTABLISHMENT" ||
    (user?.role === "ROLE_TEACHER" &&
      classroom?.mainTeacherUsername === user.username);

  const canDelete = user?.role === "ROLE_ADMIN";

  const getClassLevelLabel = (level?: string) => {
    return CLASS_LEVELS.find((l) => l.value === level)?.label || level;
  };

  const getClassLevelColor = (level?: string) => {
    switch (level?.toLowerCase()) {
      case "sixieme":
      case "cinquieme":
      case "quatrieme":
      case "troisieme":
        return "bg-blue-50 text-blue-700 border-blue-200";
      case "seconde":
      case "premiere":
      case "terminale":
        return "bg-green-50 text-green-700 border-green-200";
      case "cap1":
      case "cap2":
      case "bac_pro1":
      case "bac_pro2":
      case "bac_pro3":
        return "bg-purple-50 text-purple-700 border-purple-200";
      case "bts1":
      case "bts2":
      case "but1":
      case "but2":
      case "but3":
        return "bg-orange-50 text-orange-700 border-orange-200";
      default:
        return "bg-gray-50 text-gray-700 border-gray-200";
    }
  };

  const enrolledStudents = students.filter((student) =>
    classroom?.studentUsernames?.includes(student.username)
  );

  if (isLoading) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="flex items-center space-x-3">
          <Loader2 className="h-8 w-8 animate-spin text-primary" />
          <span className="text-lg text-gray-600">
            Chargement des détails de la classe...
          </span>
        </div>
      </div>
    );
  }

  if (error || !classroom) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center space-y-4">
          <AlertCircle className="h-12 w-12 text-red-500 mx-auto" />
          <h1 className="text-2xl font-bold text-gray-900">
            Erreur de chargement
          </h1>
          <p className="text-gray-600">{error || "Classe introuvable"}</p>
          <Link href={WEB_ROUTES.HOME}>
            <Button variant="outline" className="gap-2">
              <ArrowLeft className="h-4 w-4" />
              Retour à l'accueil
            </Button>
          </Link>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header fixe */}
      <div className="bg-white border-b border-gray-200 sticky top-0 z-10">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex items-center justify-between h-16">
            <div className="flex items-center space-x-4">
              <Link
                href={WEB_ROUTES.HOME}
                className="inline-flex items-center gap-2 text-gray-500 hover:text-gray-700 transition-colors"
              >
                <ArrowLeft className="h-4 w-4" />
                Retour
              </Link>
              <div className="h-6 w-px bg-gray-300"></div>
              <div className="flex items-center space-x-3">
                <div className="p-2 bg-primary/10 rounded-lg">
                  <BookOpen className="h-5 w-5 text-primary" />
                </div>
                <div>
                  <h1 className="text-lg font-semibold text-gray-900">
                    {classroom.className}
                  </h1>
                  <p className="text-sm text-gray-500">
                    {classroom.establishmentName}
                  </p>
                </div>
              </div>
            </div>

            <div className="flex items-center space-x-3">
              {!isEditing && canEdit && (
                <Button
                  variant="outline"
                  onClick={handleEdit}
                  className="gap-2"
                >
                  <Edit className="h-4 w-4" />
                  Modifier
                </Button>
              )}

              {isEditing && (
                <div className="flex items-center space-x-2">
                  <Button
                    variant="outline"
                    onClick={handleCancel}
                    className="gap-2"
                  >
                    <X className="h-4 w-4" />
                    Annuler
                  </Button>
                  <Button
                    onClick={handleSubmit(handleSave)}
                    disabled={isSaving}
                    className="gap-2"
                  >
                    {isSaving ? (
                      <>
                        <Loader2 className="h-4 w-4 animate-spin" />
                        Sauvegarde...
                      </>
                    ) : (
                      <>
                        <Save className="h-4 w-4" />
                        Sauvegarder
                      </>
                    )}
                  </Button>
                </div>
              )}

              {canDelete && (
                <Button
                  variant="destructive"
                  onClick={handleDelete}
                  className="gap-2"
                >
                  <Trash2 className="h-4 w-4" />
                  Supprimer
                </Button>
              )}
            </div>
          </div>
        </div>
      </div>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Grille principale */}
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          {/* Colonne principale */}
          <div className="lg:col-span-2 space-y-8">
            {/* Section informations principales */}
            <div className="bg-white border border-gray-200 rounded-lg p-6">
              <div className="flex items-center justify-between mb-6">
                <h2 className="text-xl font-semibold text-gray-900 flex items-center gap-2">
                  <Settings className="h-5 w-5 text-gray-600" />
                  Informations générales
                </h2>
                <Badge
                  variant="outline"
                  className={getClassLevelColor(classroom.classLevel)}
                >
                  {getClassLevelLabel(classroom.classLevel)}
                </Badge>
              </div>

              {isEditing ? (
                <form className="space-y-6">
                  <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                    <div className="space-y-2">
                      <Label htmlFor="className">Nom de la classe *</Label>
                      <Input
                        id="className"
                        placeholder="Ex: 6ème B, Master 1 DevOps..."
                        {...register("className")}
                        className={errors.className ? "border-red-300" : ""}
                      />
                      {errors.className && (
                        <p className="text-sm text-red-600">
                          {errors.className.message}
                        </p>
                      )}
                    </div>

                    <div className="space-y-2">
                      <Label htmlFor="classLevel">Niveau *</Label>
                      <Controller
                        name="classLevel"
                        control={control}
                        render={({ field }) => (
                          <Select
                            value={field.value}
                            onValueChange={field.onChange}
                          >
                            <SelectTrigger
                              className={
                                errors.classLevel ? "border-red-300" : ""
                              }
                            >
                              <SelectValue>
                                {CLASS_LEVELS.find(
                                  (l) => l.value === field.value
                                )?.label || "Sélectionnez un niveau"}
                              </SelectValue>
                            </SelectTrigger>
                            <SelectContent>
                              {CLASS_LEVELS.map((level) => (
                                <SelectItem
                                  key={level.value}
                                  value={level.value}
                                >
                                  {level.label}
                                </SelectItem>
                              ))}
                            </SelectContent>
                          </Select>
                        )}
                      />
                      {errors.classLevel && (
                        <p className="text-sm text-red-600">
                          {errors.classLevel.message}
                        </p>
                      )}
                    </div>

                    <div className="space-y-2">
                      <Label htmlFor="establishmentId">Établissement *</Label>
                      <Controller
                        name="establishmentId"
                        control={control}
                        render={({ field }) => (
                          <Select
                            value={field.value}
                            onValueChange={field.onChange}
                          >
                            <SelectTrigger
                              className={
                                errors.establishmentId ? "border-red-300" : ""
                              }
                            >
                              <SelectValue>
                                {establishments.find(
                                  (e) => e.id.toString() === field.value
                                )?.name || "Sélectionnez un établissement"}
                              </SelectValue>
                            </SelectTrigger>
                            <SelectContent>
                              {establishments.map((est) => (
                                <SelectItem
                                  key={est.id}
                                  value={est.id.toString()}
                                >
                                  {est.name}
                                </SelectItem>
                              ))}
                            </SelectContent>
                          </Select>
                        )}
                      />
                      {errors.establishmentId && (
                        <p className="text-sm text-red-600">
                          {errors.establishmentId.message}
                        </p>
                      )}
                    </div>

                    <div className="space-y-2">
                      <Label htmlFor="mainTeacherId">
                        Professeur principal
                      </Label>
                      <Controller
                        name="mainTeacherId"
                        control={control}
                        render={({ field }) => (
                          <Select
                            value={field.value}
                            onValueChange={field.onChange}
                          >
                            <SelectTrigger>
                              <SelectValue>
                                {field.value && field.value !== "null"
                                  ? teachers.find(
                                      (t) => t.id.toString() === field.value
                                    )?.username || "Assigner un professeur"
                                  : "Assigner un professeur"}
                              </SelectValue>
                            </SelectTrigger>
                            <SelectContent>
                              <SelectItem value="">Aucun</SelectItem>
                              {teachers.map((teacher) => (
                                <SelectItem
                                  key={teacher.id}
                                  value={teacher.id.toString()}
                                >
                                  {teacher.username}
                                </SelectItem>
                              ))}
                            </SelectContent>
                          </Select>
                        )}
                      />
                    </div>
                  </div>
                </form>
              ) : (
                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                  <div className="space-y-4">
                    <div className="flex items-center space-x-3">
                      <BookOpen className="h-5 w-5 text-gray-400" />
                      <div>
                        <p className="text-sm font-medium text-gray-500">
                          Nom de la classe
                        </p>
                        <p className="text-lg font-semibold text-gray-900">
                          {classroom.className}
                        </p>
                      </div>
                    </div>

                    <div className="flex items-center space-x-3">
                      <Building className="h-5 w-5 text-gray-400" />
                      <div>
                        <p className="text-sm font-medium text-gray-500">
                          Établissement
                        </p>
                        <p className="text-lg font-semibold text-gray-900">
                          {classroom.establishmentName}
                        </p>
                      </div>
                    </div>
                  </div>

                  <div className="space-y-4">
                    <div className="flex items-center space-x-3">
                      <GraduationCap className="h-5 w-5 text-gray-400" />
                      <div>
                        <p className="text-sm font-medium text-gray-500">
                          Niveau
                        </p>
                        <p className="text-lg font-semibold text-gray-900">
                          {getClassLevelLabel(classroom.classLevel)}
                        </p>
                      </div>
                    </div>

                    <div className="flex items-center space-x-3">
                      <Users className="h-5 w-5 text-gray-400" />
                      <div>
                        <p className="text-sm font-medium text-gray-500">
                          Professeur principal
                        </p>
                        <p className="text-lg font-semibold text-gray-900">
                          {classroom.mainTeacherUsername || "Non assigné"}
                        </p>
                      </div>
                    </div>
                  </div>
                </div>
              )}
            </div>

            {/* Section cours */}
            <div className="bg-white border border-gray-200 rounded-lg p-6">
              <div className="flex items-center justify-between mb-6">
                <h2 className="text-xl font-semibold text-gray-900 flex items-center gap-2">
                  <FileText className="h-5 w-5 text-gray-600" />
                  Cours ({courses.length})
                </h2>
                {canEdit && (
                  <Link
                    href={`${
                      WEB_ROUTES.COURSES.CREATE
                    }?classroomId=${classroomId}&classroomName=${encodeURIComponent(
                      classroom.className
                    )}`}
                  >
                    <Button variant="outline" className="gap-2">
                      <BookPlus className="h-4 w-4" />
                      Ajouter un cours
                    </Button>
                  </Link>
                )}
              </div>

              {courses.length === 0 ? (
                <div className="text-center py-8">
                  <FileText className="h-12 w-12 text-gray-300 mx-auto mb-4" />
                  <p className="text-gray-500">Aucun cours pour cette classe</p>
                  {canEdit && (
                    <Link
                      href={`${
                        WEB_ROUTES.COURSES.CREATE
                      }?classroomId=${classroomId}&classroomName=${encodeURIComponent(
                        classroom.className
                      )}`}
                    >
                      <Button variant="outline" className="mt-4 gap-2">
                        <Plus className="h-4 w-4" />
                        Créer le premier cours
                      </Button>
                    </Link>
                  )}
                </div>
              ) : (
                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                  {courses.map((course, index) => (
                    <div
                      key={course.id}
                      className="border border-gray-200 rounded-lg p-4 hover:border-gray-300 transition-colors"
                    >
                      <div className="flex items-start justify-between">
                        <div className="flex-1">
                          <h3 className="font-semibold text-gray-900 mb-1">
                            {course.courseName}
                          </h3>
                          <p className="text-sm text-gray-500 mb-2">
                            Enseignant:{" "}
                            {course.teacherUsername || "Non assigné"}
                          </p>
                        </div>
                        <div className="flex items-center space-x-1">
                          <Link href={WEB_ROUTES.COURSES.DETAIL(course.id)}>
                            <Button variant="ghost" size="sm">
                              <Eye className="h-4 w-4" />
                            </Button>
                          </Link>
                          {canEdit && (
                            <Link href={WEB_ROUTES.COURSES.DETAIL(course.id)}>
                              <Button variant="ghost" size="sm">
                                <Edit className="h-4 w-4" />
                              </Button>
                            </Link>
                          )}
                        </div>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>

            {/* Section étudiants */}
            <div className="bg-white border border-gray-200 rounded-lg p-6">
              <div className="flex items-center justify-between mb-6">
                <h2 className="text-xl font-semibold text-gray-900 flex items-center gap-2">
                  <Users className="h-5 w-5 text-gray-600" />
                  Étudiants ({enrolledStudents.length})
                </h2>
                {canEdit && (
                  <Button variant="outline" className="gap-2">
                    <UserPlus className="h-4 w-4" />
                    Ajouter un étudiant
                  </Button>
                )}
              </div>

              {enrolledStudents.length === 0 ? (
                <div className="text-center py-8">
                  <Users className="h-12 w-12 text-gray-300 mx-auto mb-4" />
                  <p className="text-gray-500">Aucun étudiant inscrit</p>
                  {canEdit && (
                    <Button variant="outline" className="mt-4 gap-2">
                      <Plus className="h-4 w-4" />
                      Inscrire des étudiants
                    </Button>
                  )}
                </div>
              ) : (
                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
                  {enrolledStudents.map((student, index) => (
                    <div
                      key={student.id}
                      className="border border-gray-200 rounded-lg p-4 hover:border-gray-300 transition-colors"
                    >
                      <div className="flex items-center space-x-3">
                        <div className="w-10 h-10 bg-primary/10 rounded-full flex items-center justify-center">
                          <span className="font-semibold text-primary text-sm">
                            {student.username.charAt(0).toUpperCase()}
                          </span>
                        </div>
                        <div className="flex-1 min-w-0">
                          <p className="font-medium text-gray-900 truncate">
                            {student.username}
                          </p>
                          <p className="text-sm text-gray-500">Étudiant</p>
                        </div>
                        <div className="flex items-center space-x-1">
                          <Link href={WEB_ROUTES.USER_DETAIL(student.id)}>
                            <Button variant="ghost" size="sm">
                              <Eye className="h-4 w-4" />
                            </Button>
                          </Link>
                          {canEdit && (
                            <Button variant="ghost" size="sm">
                              <Mail className="h-4 w-4" />
                            </Button>
                          )}
                        </div>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>

          {/* Sidebar droite */}
          <div className="space-y-6">
            {/* Statistiques rapides */}
            <div className="bg-white border border-gray-200 rounded-lg p-6">
              <h3 className="text-lg font-semibold text-gray-900 mb-4 flex items-center gap-2">
                <Target className="h-5 w-5 text-gray-600" />
                Statistiques
              </h3>
              <div className="space-y-4">
                <div className="flex items-center justify-between">
                  <span className="text-sm text-gray-600">
                    Étudiants inscrits
                  </span>
                  <span className="font-semibold text-lg text-primary">
                    {enrolledStudents.length}
                  </span>
                </div>
                <div className="flex items-center justify-between">
                  <span className="text-sm text-gray-600">Cours actifs</span>
                  <span className="font-semibold text-lg text-primary">
                    {courses.length}
                  </span>
                </div>
              </div>
            </div>

            {/* Activité récente */}
            <div className="bg-white border border-gray-200 rounded-lg p-6">
              <h3 className="text-lg font-semibold text-gray-900 mb-4 flex items-center gap-2">
                <Clock className="h-5 w-5 text-gray-600" />
                Activité récente
              </h3>
              <div className="text-center py-8">
                <Clock className="h-12 w-12 text-gray-300 mx-auto mb-4" />
                <p className="text-gray-500">
                  Aucune activité récente disponible
                </p>
                <p className="text-xs text-gray-400 mt-2">
                  L'historique des activités sera disponible prochainement
                </p>
              </div>
            </div>

            {/* Actions rapides */}
            <div className="bg-white border border-gray-200 rounded-lg p-6">
              <h3 className="text-lg font-semibold text-gray-900 mb-4 flex items-center gap-2">
                <Award className="h-5 w-5 text-gray-600" />
                Actions rapides
              </h3>
              <div className="space-y-3">
                <Button
                  variant="outline"
                  className="w-full justify-start gap-2"
                >
                  <FileText className="h-4 w-4" />
                  Générer un rapport
                </Button>
                <Button
                  variant="outline"
                  className="w-full justify-start gap-2"
                >
                  <Mail className="h-4 w-4" />
                  Contacter les parents
                </Button>
                <Button
                  variant="outline"
                  className="w-full justify-start gap-2"
                >
                  <Calendar className="h-4 w-4" />
                  Planifier un événement
                </Button>
                <Button
                  variant="outline"
                  className="w-full justify-start gap-2"
                >
                  <Globe className="h-4 w-4" />
                  Exporter les données
                </Button>
              </div>
            </div>

            {/* Informations de contact */}
            <div className="bg-white border border-gray-200 rounded-lg p-6">
              <h3 className="text-lg font-semibold text-gray-900 mb-4 flex items-center gap-2">
                <Phone className="h-5 w-5 text-gray-600" />
                Contact
              </h3>
              <div className="text-center py-8">
                <Phone className="h-12 w-12 text-gray-300 mx-auto mb-4" />
                <p className="text-gray-500">
                  Informations de contact non disponibles
                </p>
                <p className="text-xs text-gray-400 mt-2">
                  Les coordonnées seront disponibles prochainement
                </p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
