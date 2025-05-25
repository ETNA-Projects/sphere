"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { userService } from "@/services/user.service";
import type { UserDto } from "@/dto/user.dto";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { useAuth } from "@/hooks/useAuth";
import { isAdmin } from "@/lib/roles";

export default function UserListPage() {
  const [users, setUsers] = useState<UserDto[]>([]);
  const [loading, setLoading] = useState(true);
  const { user: currentUser } = useAuth();

  useEffect(() => {
    const fetchUsers = async () => {
      try {
        const data = await userService.getAll();
        setUsers(data);
      } finally {
        setLoading(false);
      }
    };

    fetchUsers();
  }, []);

  const handleDelete = async (id: number) => {
    await userService.delete(id);
    setUsers((prev) => prev.filter((u) => u.id !== id));
  };

  if (loading) return <p className="text-center mt-10">Chargement...</p>;

  return (
    <div className="max-w-5xl mx-auto px-4 py-8">
      <h1 className="text-3xl font-bold text-center mb-10">Utilisateurs</h1>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
        {users.map((user) => (
          <Card key={user.id} className="shadow-md border bg-background">
            <CardHeader>
              <CardTitle className="text-lg">
                <Link
                  href={`/users/${user.id}`}
                  className="hover:underline underline-offset-4"
                >
                  {user.username}
                </Link>
              </CardTitle>
              <p className="text-sm text-muted-foreground">{user.role}</p>
            </CardHeader>
          </Card>
        ))}
      </div>
    </div>
  );
}
