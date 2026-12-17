"use client";

import { useState } from "react";
import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import {
  Plane,
  Ticket,
  ShieldCheck,
  LogOut,
  LogIn,
  UserPlus,
  UserCircle,
} from "lucide-react";
import { useAuth } from "@/context/AuthContext";
import { ConfirmDialog } from "@/components/ConfirmDialog";

export function Navbar() {
  const pathname = usePathname();
  const router = useRouter();
  const { user, logout } = useAuth();
  const [confirmLogoutOpen, setConfirmLogoutOpen] = useState(false);

  const handleLogout = async () => {
    setConfirmLogoutOpen(false);
    await logout();
    router.push("/");
  };

  const navLinkClass = (href: string) =>
    `inline-flex items-center gap-2 px-3.5 py-2 rounded-lg text-sm font-medium transition-colors ${
      pathname === href
        ? "bg-sky-50 text-sky-700"
        : "text-slate-600 hover:text-slate-900 hover:bg-slate-100"
    }`;

  return (
    <>
      <header className="sticky top-0 z-40 border-b border-slate-200/80 bg-white/90 backdrop-blur-md print:hidden">
        <div className="mx-auto flex h-16 max-w-7xl items-center justify-between px-4 sm:px-6 lg:px-8">
          <div className="flex items-center gap-8">
            <Link href="/" className="flex items-center gap-2.5 group">
              <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-gradient-to-br from-sky-600 to-indigo-700 text-white shadow-sm group-hover:shadow-md transition-shadow">
                <Plane className="h-5 w-5 -rotate-12" />
              </div>
              <div>
                <span className="text-lg font-bold tracking-tight text-slate-900">
                  EasyGo
                </span>
                <span className="ml-1.5 hidden sm:inline-block rounded-full bg-sky-100 px-2 py-0.5 text-[10px] font-semibold uppercase tracking-wider text-sky-700">
                  Airlines
                </span>
              </div>
            </Link>

            <nav className="hidden md:flex items-center gap-1">
              <Link href="/" className={navLinkClass("/")}>
                <Plane className="h-4 w-4" />
                Search Flights
              </Link>
              {user && (
                <>
                  <Link href="/bookings" className={navLinkClass("/bookings")}>
                    <Ticket className="h-4 w-4" />
                    My Bookings
                  </Link>
                  <Link href="/profile" className={navLinkClass("/profile")}>
                    <UserCircle className="h-4 w-4" />
                    Profile
                  </Link>
                </>
              )}
              {user?.role === "ADMIN" && (
                <Link href="/admin" className={navLinkClass("/admin")}>
                  <ShieldCheck className="h-4 w-4" />
                  Admin Portal
                </Link>
              )}
            </nav>
          </div>

          <div className="flex items-center gap-3">
            {user ? (
              <>
                <Link
                  href="/profile"
                  className="hidden sm:flex items-center gap-2 rounded-full border border-slate-200 bg-slate-50 px-3 py-1.5 hover:border-sky-300 transition-colors"
                >
                  <div className="flex h-6 w-6 items-center justify-center rounded-full bg-sky-600 text-xs font-bold text-white">
                    {user.userName.charAt(0).toUpperCase()}
                  </div>
                  <span className="text-sm font-medium text-slate-800">
                    {user.userName}
                  </span>
                  <span className="rounded bg-slate-200 px-1.5 py-0.5 text-[10px] font-semibold text-slate-700">
                    {user.role}
                  </span>
                </Link>
                <button
                  onClick={() => setConfirmLogoutOpen(true)}
                  className="inline-flex items-center gap-1.5 rounded-lg border border-slate-200 bg-white px-3 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50 hover:text-rose-600 transition-colors cursor-pointer"
                >
                  <LogOut className="h-4 w-4" />
                  <span className="hidden sm:inline">Logout</span>
                </button>
              </>
            ) : (
              <>
                <Link
                  href="/login"
                  className="inline-flex items-center gap-1.5 rounded-lg px-3.5 py-2 text-sm font-medium text-slate-700 hover:bg-slate-100 transition-colors"
                >
                  <LogIn className="h-4 w-4" />
                  Sign In
                </Link>
                <Link
                  href="/register"
                  className="inline-flex items-center gap-1.5 rounded-lg bg-sky-600 px-4 py-2 text-sm font-semibold text-white shadow-sm hover:bg-sky-700 transition-colors"
                >
                  <UserPlus className="h-4 w-4" />
                  Register
                </Link>
              </>
            )}
          </div>
        </div>
      </header>

      <ConfirmDialog
        open={confirmLogoutOpen}
        title="Sign out of EasyGo?"
        description="Your active session and JWT token will be revoked immediately."
        confirmLabel="Sign Out"
        variant="danger"
        onConfirm={handleLogout}
        onCancel={() => setConfirmLogoutOpen(false)}
      />
    </>
  );
}
