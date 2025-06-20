"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import { establishmentService } from "@/services/establishment.service";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { Alert, AlertDescription } from "@/components/ui/alert";
import { toast } from "sonner";
import {
  Building2,
  MapPin,
  Users,
  ArrowLeft,
  Loader2,
  CheckCircle,
  AlertCircle,
} from "lucide-react";
import Link from "next/link";
import { WEB_ROUTES } from "@/constants/routes";
import type { CreateEstablishmentRequest } from "@/dto/establishment.dto";

// Schéma de validation pour l'établissement
const establishmentSchema = z.object({
  name: z.string().min(2, "Le nom doit contenir au moins 2 caractères"),
  type: z.string().min(1, "Veuillez sélectionner un type"),
  // Adresse
  street: z.string().min(5, "L'adresse doit contenir au moins 5 caractères"),
  postalCode: z.string().min(4, "Code postal invalide"),
  city: z.string().min(2, "La ville doit contenir au moins 2 caractères"),
  country: z.string().min(2, "Le pays doit contenir au moins 2 caractères"),
});

type EstablishmentFormData = z.infer<typeof establishmentSchema>;

const ESTABLISHMENT_TYPES = [
  { value: "COLLEGE", label: "Collège" },
  { value: "LYCEE_GENERAL", label: "Lycée général" },
  { value: "LYCEE_TECHNOLOGIQUE", label: "Lycée technologique" },
  { value: "LYCEE_PROFESSIONNEL", label: "Lycée professionnel" },
  { value: "BTS", label: "BTS" },
  { value: "IUT", label: "IUT" },
  { value: "CFA", label: "CFA" },
  { value: "AUTRE", label: "Autre" },
];

export default function CreateEstablishmentPage() {
  const router = useRouter();
  const [isLoading, setIsLoading] = useState(false);
  const [step, setStep] = useState(1);

  const {
    register,
    handleSubmit,
    formState: { errors },
    setValue,
    watch,
  } = useForm<EstablishmentFormData>({
    resolver: zodResolver(establishmentSchema),
    defaultValues: {
      country: "France",
    },
  });

  const watchedValues = watch();

  const onSubmit = async (data: EstablishmentFormData) => {
    setIsLoading(true);
    try {
      // Créer l'établissement avec l'adresse incluse
      const establishmentData: CreateEstablishmentRequest = {
        name: data.name,
        type: data.type,
        address: {
          street: data.street,
          postalCode: data.postalCode,
          city: data.city,
          country: data.country,
        },
        managerIds: [], // Sera géré plus tard
      };

      const createdEstablishment = await establishmentService.create(
        establishmentData
      );

      toast.success("Établissement créé avec succès !", {
        description: `${data.name} a été ajouté à la plateforme.`,
      });

      // Rediriger vers la page d'accueil ou la liste des établissements
      router.push(WEB_ROUTES.HOME);
    } catch (error: any) {
      console.error("Erreur lors de la création:", error);
      toast.error("Erreur lors de la création", {
        description:
          error.message ||
          "Une erreur est survenue lors de la création de l'établissement.",
      });
    } finally {
      setIsLoading(false);
    }
  };

  const nextStep = () => {
    if (step === 1 && watchedValues.name && watchedValues.type) {
      setStep(2);
    }
  };

  const prevStep = () => {
    setStep(1);
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-background via-background to-muted/20 py-8">
      <div className="container mx-auto px-4 max-w-4xl">
        {/* Header */}
        <div className="mb-8">
          <Link
            href={WEB_ROUTES.HOME}
            className="inline-flex items-center gap-2 text-muted-foreground hover:text-foreground transition-colors mb-4"
          >
            <ArrowLeft className="h-4 w-4" />
            Retour à l'accueil
          </Link>
          <div className="flex items-center gap-3">
            <div className="p-2 bg-primary/10 rounded-full">
              <Building2 className="h-6 w-6 text-primary" />
            </div>
            <div>
              <h1 className="text-3xl font-bold">
                Créer un nouvel établissement
              </h1>
              <p className="text-muted-foreground">
                Ajoutez un nouvel établissement à la plateforme Sphere
              </p>
            </div>
          </div>
        </div>

        {/* Indicateur de progression */}
        <div className="mb-8">
          <div className="flex items-center justify-center space-x-4">
            <div
              className={`flex items-center space-x-2 ${
                step >= 1 ? "text-primary" : "text-muted-foreground"
              }`}
            >
              <div
                className={`w-8 h-8 rounded-full flex items-center justify-center border-2 ${
                  step >= 1
                    ? "bg-primary text-primary-foreground border-primary"
                    : "border-muted-foreground"
                }`}
              >
                {step > 1 ? <CheckCircle className="h-4 w-4" /> : "1"}
              </div>
              <span className="text-sm font-medium">
                Informations générales
              </span>
            </div>
            <div className="w-16 h-0.5 bg-muted"></div>
            <div
              className={`flex items-center space-x-2 ${
                step >= 2 ? "text-primary" : "text-muted-foreground"
              }`}
            >
              <div
                className={`w-8 h-8 rounded-full flex items-center justify-center border-2 ${
                  step >= 2
                    ? "bg-primary text-primary-foreground border-primary"
                    : "border-muted-foreground"
                }`}
              >
                2
              </div>
              <span className="text-sm font-medium">Adresse</span>
            </div>
          </div>
        </div>

        <form onSubmit={handleSubmit(onSubmit)} className="space-y-8">
          {/* Étape 1: Informations générales */}
          {step === 1 && (
            <Card className="shadow-lg">
              <CardHeader>
                <CardTitle className="flex items-center gap-2">
                  <Building2 className="h-5 w-5" />
                  Informations générales
                </CardTitle>
                <CardDescription>
                  Renseignez les informations de base de l'établissement
                </CardDescription>
              </CardHeader>
              <CardContent className="space-y-6">
                <div className="space-y-2">
                  <Label htmlFor="name">Nom de l'établissement *</Label>
                  <Input
                    id="name"
                    placeholder="Ex: Lycée Victor Hugo"
                    {...register("name")}
                    className={errors.name ? "border-destructive" : ""}
                  />
                  {errors.name && (
                    <p className="text-sm text-destructive">
                      {errors.name.message}
                    </p>
                  )}
                </div>

                <div className="space-y-2">
                  <Label htmlFor="type">Type d'établissement *</Label>
                  <Select
                    value={watchedValues.type}
                    onValueChange={(value) => setValue("type", value)}
                  >
                    <SelectTrigger
                      className={errors.type ? "border-destructive" : ""}
                    >
                      <SelectValue>
                        {watchedValues.type
                          ? ESTABLISHMENT_TYPES.find(
                              (t) => t.value === watchedValues.type
                            )?.label
                          : "Sélectionnez un type"}
                      </SelectValue>
                    </SelectTrigger>
                    <SelectContent>
                      {ESTABLISHMENT_TYPES.map((type) => (
                        <SelectItem key={type.value} value={type.value}>
                          {type.label}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                  {errors.type && (
                    <p className="text-sm text-destructive">
                      {errors.type.message}
                    </p>
                  )}
                </div>

                <Alert className="border-blue-200 bg-blue-50">
                  <AlertCircle className="h-4 w-4 text-blue-600" />
                  <AlertDescription className="text-blue-800">
                    <strong>Note :</strong> Vous pourrez ajouter des
                    gestionnaires et configurer les détails supplémentaires
                    après la création de l'établissement.
                  </AlertDescription>
                </Alert>

                <div className="flex justify-end">
                  <Button
                    type="button"
                    onClick={nextStep}
                    disabled={!watchedValues.name || !watchedValues.type}
                    className="gap-2"
                  >
                    Suivant
                    <ArrowLeft className="h-4 w-4 rotate-180" />
                  </Button>
                </div>
              </CardContent>
            </Card>
          )}

          {/* Étape 2: Adresse */}
          {step === 2 && (
            <Card className="shadow-lg">
              <CardHeader>
                <CardTitle className="flex items-center gap-2">
                  <MapPin className="h-5 w-5" />
                  Adresse de l'établissement
                </CardTitle>
                <CardDescription>
                  Renseignez l'adresse complète de l'établissement
                </CardDescription>
              </CardHeader>
              <CardContent className="space-y-6">
                <div className="space-y-2">
                  <Label htmlFor="street">Adresse *</Label>
                  <Input
                    id="street"
                    placeholder="Ex: 123 Rue de la République"
                    {...register("street")}
                    className={errors.street ? "border-destructive" : ""}
                  />
                  {errors.street && (
                    <p className="text-sm text-destructive">
                      {errors.street.message}
                    </p>
                  )}
                </div>

                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                  <div className="space-y-2">
                    <Label htmlFor="postalCode">Code postal *</Label>
                    <Input
                      id="postalCode"
                      placeholder="Ex: 75001"
                      {...register("postalCode")}
                      className={errors.postalCode ? "border-destructive" : ""}
                    />
                    {errors.postalCode && (
                      <p className="text-sm text-destructive">
                        {errors.postalCode.message}
                      </p>
                    )}
                  </div>

                  <div className="space-y-2">
                    <Label htmlFor="city">Ville *</Label>
                    <Input
                      id="city"
                      placeholder="Ex: Paris"
                      {...register("city")}
                      className={errors.city ? "border-destructive" : ""}
                    />
                    {errors.city && (
                      <p className="text-sm text-destructive">
                        {errors.city.message}
                      </p>
                    )}
                  </div>
                </div>

                <div className="space-y-2">
                  <Label htmlFor="country">Pays *</Label>
                  <Input
                    id="country"
                    placeholder="Ex: France"
                    {...register("country")}
                    className={errors.country ? "border-destructive" : ""}
                  />
                  {errors.country && (
                    <p className="text-sm text-destructive">
                      {errors.country.message}
                    </p>
                  )}
                </div>

                <Alert className="border-green-200 bg-green-50">
                  <CheckCircle className="h-4 w-4 text-green-600" />
                  <AlertDescription className="text-green-800">
                    <strong>Récapitulatif :</strong> {watchedValues.name} (
                    {watchedValues.type})
                  </AlertDescription>
                </Alert>

                <div className="flex justify-between">
                  <Button
                    type="button"
                    variant="outline"
                    onClick={prevStep}
                    className="gap-2"
                  >
                    <ArrowLeft className="h-4 w-4" />
                    Retour
                  </Button>
                  <Button type="submit" disabled={isLoading} className="gap-2">
                    {isLoading ? (
                      <>
                        <Loader2 className="h-4 w-4 animate-spin" />
                        Création en cours...
                      </>
                    ) : (
                      <>
                        <Building2 className="h-4 w-4" />
                        Créer l'établissement
                      </>
                    )}
                  </Button>
                </div>
              </CardContent>
            </Card>
          )}
        </form>
      </div>
    </div>
  );
}
