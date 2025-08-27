// frontend/src/app/layout.tsx
import type { Metadata } from "next";
import "./globals.css";
import Navbar from "./components/Navbar";
import AuthGuard from "./components/AuthGuard";
import Footer from "./components/Footer"; // Import the new Footer component
// If you're using a different font or no font, you might remove the 'Inter' import and usage.
// For example, if you don't need a specific font, you can remove the 'inter' constant.
// import { Inter } from "next/font/google";
// const inter = Inter({ subsets: ["latin"] });

export const metadata: Metadata = {
  title: "Ticketing System",
  description: "A full-stack ticketing system built with Next.js and Spring Boot",
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="en">
      <body className="flex flex-col min-h-screen bg-gray-100">
        <Navbar />
        <main className="flex-grow">
          <AuthGuard>
            {children}
          </AuthGuard>
        </main>
        <Footer />
      </body>
    </html>
  );
}
