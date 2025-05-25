"use client";

import { useFieldArray, useFormContext } from "react-hook-form";
import {
  FormField,
  FormItem,
  FormLabel,
  FormControl,
  FormMessage,
} from "@/components/ui/form";
import { Input } from "@/components/ui/input";
import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";
import { Separator } from "@/components/ui/separator";
import { Plus, X, MapPin, Save, X as Cancel } from "lucide-react";
import { UserFormValues } from "@/models/user.model";
import { ADDRESS_FIELDS } from "@/constants/addressFields";

interface Props {
  canEdit: boolean;
  isEditing: boolean;
  onRemoveAddress: (id?: number) => Promise<void>;
  onCancel: () => void;
}

export default function UserForm({
  canEdit,
  isEditing,
  onRemoveAddress,
  onCancel,
}: Props) {
  const {
    control,
    formState: { isDirty },
  } = useFormContext<UserFormValues>();
  const { fields, append, remove } = useFieldArray({
    control,
    name: "addresses",
    keyName: "fieldId",
  });

  if (!canEdit) {
    return (
      <div className="space-y-6">
        <FormField
          control={control}
          name="username"
          render={({ field }) => (
            <FormItem>
              <FormLabel>Nom d'utilisateur</FormLabel>
              <FormControl>
                <Input {...field} disabled />
              </FormControl>
            </FormItem>
          )}
        />

        <div className="space-y-4">
          <div className="flex items-center gap-2">
            <MapPin className="h-5 w-5 text-muted-foreground" />
            <h3 className="text-lg font-semibold">Adresses</h3>
          </div>
          <Separator />

          <div className="space-y-4">
            {fields.map((field, index) => (
              <Card key={field.fieldId}>
                <CardContent className="pt-6 grid gap-4">
                  {ADDRESS_FIELDS.map(({ name, label }) => (
                    <FormField
                      key={name}
                      control={control}
                      name={`addresses.${index}.${name}` as any}
                      render={({ field }) => (
                        <FormItem>
                          <FormLabel>{label}</FormLabel>
                          <FormControl>
                            <Input {...field} disabled={!canEdit} />
                          </FormControl>
                          <FormMessage />
                        </FormItem>
                      )}
                    />
                  ))}
                </CardContent>
              </Card>
            ))}

            {fields.length === 0 && (
              <Card>
                <CardContent className="py-8 text-center text-muted-foreground">
                  Aucune adresse enregistrée
                </CardContent>
              </Card>
            )}
          </div>
        </div>
      </div>
    );
  }

  if (!isEditing) {
    return (
      <div className="space-y-6">
        <FormField
          control={control}
          name="username"
          render={({ field }) => (
            <FormItem>
              <FormLabel>Nom d'utilisateur</FormLabel>
              <FormControl>
                <Input {...field} disabled />
              </FormControl>
            </FormItem>
          )}
        />

        <div className="space-y-4">
          <div className="flex items-center gap-2">
            <MapPin className="h-5 w-5 text-muted-foreground" />
            <h3 className="text-lg font-semibold">Adresses</h3>
          </div>
          <Separator />

          <div className="space-y-4">
            {fields.map((field, index) => (
              <Card key={field.fieldId}>
                <CardContent className="pt-6 grid gap-4">
                  {ADDRESS_FIELDS.map(({ name, label }) => (
                    <FormField
                      key={name}
                      control={control}
                      name={`addresses.${index}.${name}` as any}
                      render={({ field }) => (
                        <FormItem>
                          <FormLabel>{label}</FormLabel>
                          <FormControl>
                            <Input {...field} disabled />
                          </FormControl>
                        </FormItem>
                      )}
                    />
                  ))}
                </CardContent>
              </Card>
            ))}

            {fields.length === 0 && (
              <Card>
                <CardContent className="py-8 text-center text-muted-foreground">
                  Aucune adresse enregistrée
                </CardContent>
              </Card>
            )}
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <FormField
        control={control}
        name="username"
        render={({ field }) => (
          <FormItem>
            <FormLabel>Nom d'utilisateur</FormLabel>
            <FormControl>
              <Input {...field} />
            </FormControl>
            <FormMessage />
          </FormItem>
        )}
      />

      <div className="space-y-4">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <MapPin className="h-5 w-5 text-muted-foreground" />
            <h3 className="text-lg font-semibold">Adresses</h3>
          </div>
          <Button
            type="button"
            variant="outline"
            size="sm"
            onClick={() =>
              append({ street: "", postalCode: "", city: "", country: "" })
            }
          >
            <Plus className="h-4 w-4 mr-2" />
            Ajouter
          </Button>
        </div>
        <Separator />

        <div className="space-y-4">
          {fields.map((field, index) => (
            <Card key={field.fieldId} className="relative">
              <Button
                type="button"
                variant="ghost"
                size="icon"
                className="absolute right-2 top-2"
                onClick={async () => {
                  await onRemoveAddress(field.id);
                  remove(index);
                }}
              >
                <X className="h-4 w-4" />
              </Button>
              <CardContent className="pt-6 grid gap-4">
                {ADDRESS_FIELDS.map(({ name, label }) => (
                  <FormField
                    key={name}
                    control={control}
                    name={`addresses.${index}.${name}` as any}
                    render={({ field }) => (
                      <FormItem>
                        <FormLabel>{label}</FormLabel>
                        <FormControl>
                          <Input {...field} />
                        </FormControl>
                        <FormMessage />
                      </FormItem>
                    )}
                  />
                ))}
              </CardContent>
            </Card>
          ))}
        </div>
      </div>

      <div className="flex justify-end gap-2">
        <Button type="button" variant="outline" onClick={onCancel}>
          <Cancel className="h-4 w-4 mr-2" />
          Annuler
        </Button>
        <Button type="submit" disabled={!isDirty}>
          <Save className="h-4 w-4 mr-2" />
          Enregistrer
        </Button>
      </div>
    </div>
  );
}
