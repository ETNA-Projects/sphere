"use client";

export default function ProfilePage() {
  // Données fictives du profil
  const profileData = {
    username: "John Doe",
    email: "john.doe@example.com",
    role: "Utilisateur",
    joinDate: "01/01/2024",
    bio: "Développeur passionné par les nouvelles technologies.",
    stats: {
      posts: 42,
      followers: 156,
      following: 89,
    },
  };

  return (
    <>
      <h1>Profile</h1>
    </>
  );
}
