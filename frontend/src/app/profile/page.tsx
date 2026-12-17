"use client";

import { useCallback, useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import {
  UserCircle,
  Save,
  Trash2,
  AlertCircle,
  CheckCircle2,
} from "lucide-react";
import { useAuth } from "@/context/AuthContext";
import { apiRequest, ApiClientError } from "@/lib/api";
import { ConfirmDialog } from "@/components/ConfirmDialog";
import { CustomerCategory, UserResponse } from "@/types/api";

export default function ProfilePage() {
  const router = useRouter();
  const { user, loading: authLoading, logout } = useAuth();

  const [form, setForm] = useState({
    password: "",
    customerCategory: "SILVER" as CustomerCategory,
    phone: "",
    emailId: "",
    address1: "",
    address2: "",
    city: "",
    state: "",
    country: "",
    zipCode: "",
    dob: "",
  });

  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});
  const [notice, setNotice] = useState<string | null>(null);

  const [confirmSaveOpen, setConfirmSaveOpen] = useState(false);
  const [confirmDeleteOpen, setConfirmDeleteOpen] = useState(false);
  const [deleting, setDeleting] = useState(false);

  const loadProfile = useCallback(async () => {
    if (!user) return;
    setLoading(true);
    setError(null);
    try {
      const profile = await apiRequest<UserResponse>(
        `/users/profile/${user.userId}`
      );
      setForm({
        password: "",
        customerCategory: profile.customerCategory ?? "SILVER",
        phone: String(profile.phone ?? ""),
        emailId: profile.emailId ?? "",
        address1: profile.address1 ?? "",
        address2: profile.address2 ?? "",
        city: profile.city ?? "",
        state: profile.state ?? "",
        country: profile.country ?? "",
        zipCode: profile.zipCode ? String(profile.zipCode) : "",
        dob: profile.dob ?? "",
      });
    } catch (err) {
      setError(
        err instanceof ApiClientError ? err.message : "Failed to load profile"
      );
    } finally {
      setLoading(false);
    }
  }, [user]);

  useEffect(() => {
    if (!authLoading && !user) {
      router.push("/login");
      return;
    }
    if (user) {
      loadProfile();
    }
  }, [authLoading, user, router, loadProfile]);

  const handleRequestSave = (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setFieldErrors({});
    setNotice(null);

    if (form.password && form.password.length < 6) {
      setFieldErrors({ password: "Password must be at least 6 characters" });
      return;
    }
    if (!form.phone || Number(form.phone) <= 0) {
      setFieldErrors({ phone: "Valid positive phone number is required" });
      return;
    }
    setConfirmSaveOpen(true);
  };

  const handleConfirmSave = async () => {
    if (!user) return;
    setSaving(true);
    setConfirmSaveOpen(false);
    try {
      await apiRequest<UserResponse>(`/users/${user.userId}`, {
        method: "PUT",
        body: JSON.stringify({
          password: form.password.trim() || undefined,
          customerCategory: form.customerCategory,
          phone: Number(form.phone),
          emailId: form.emailId.trim(),
          address1: form.address1.trim() || undefined,
          address2: form.address2.trim() || undefined,
          city: form.city.trim() || undefined,
          state: form.state.trim() || undefined,
          country: form.country.trim() || undefined,
          zipCode: form.zipCode ? Number(form.zipCode) : undefined,
          dob: form.dob || undefined,
        }),
      });
      setForm((prev) => ({ ...prev, password: "" }));
      setNotice("Profile updated successfully.");
    } catch (err) {
      if (err instanceof ApiClientError) {
        setError(err.message);
        if (err.validationErrors) setFieldErrors(err.validationErrors);
      } else {
        setError("Failed to update profile");
      }
    } finally {
      setSaving(false);
    }
  };

  const handleConfirmDeleteAccount = async () => {
    if (!user) return;
    setDeleting(true);
    try {
      await apiRequest<void>(`/users/${user.userId}`, { method: "DELETE" });
      setConfirmDeleteOpen(false);
      await logout();
      router.push("/");
    } catch (err) {
      setError(
        err instanceof ApiClientError ? err.message : "Failed to delete account"
      );
      setConfirmDeleteOpen(false);
    } finally {
      setDeleting(false);
    }
  };

  if (authLoading || loading || !user) {
    return (
      <div className="mx-auto max-w-3xl px-4 py-12 text-center text-sm text-slate-500">
        Loading profile...
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-3xl px-4 py-10 sm:px-6 lg:px-8">
      <div className="rounded-2xl border border-slate-200 bg-white p-8 shadow-sm">
        <div className="flex items-center justify-between border-b border-slate-100 pb-5">
          <div className="flex items-center gap-3">
            <div className="flex h-12 w-12 items-center justify-center rounded-2xl bg-sky-600 text-white">
              <UserCircle className="h-7 w-7" />
            </div>
            <div>
              <h1 className="text-xl font-bold text-slate-900">
                {user.userName}
              </h1>
              <p className="text-sm text-slate-500">
                Role: {user.role} • Manage your contact details &amp; membership
                tier
              </p>
            </div>
          </div>

          <button
            type="button"
            onClick={() => setConfirmDeleteOpen(true)}
            className="inline-flex items-center gap-1.5 rounded-xl border border-rose-200 bg-rose-50 px-3.5 py-2 text-xs font-semibold text-rose-700 hover:bg-rose-100 cursor-pointer"
          >
            <Trash2 className="h-4 w-4" />
            Delete Account
          </button>
        </div>

        {notice && (
          <div className="mt-5 flex items-center gap-2 rounded-xl border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm text-emerald-800">
            <CheckCircle2 className="h-4 w-4 shrink-0" />
            {notice}
          </div>
        )}

        {error && (
          <div className="mt-5 flex items-center gap-2 rounded-xl border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700">
            <AlertCircle className="h-4 w-4 shrink-0" />
            {error}
          </div>
        )}

        <form
          onSubmit={handleRequestSave}
          className="mt-6 grid grid-cols-1 gap-4 sm:grid-cols-2"
        >
          <div>
            <label className="mb-1 block text-xs font-semibold uppercase text-slate-500">
              Email *
            </label>
            <input
              type="email"
              required
              value={form.emailId}
              onChange={(e) => setForm({ ...form, emailId: e.target.value })}
              className="w-full rounded-xl border border-slate-200 px-3.5 py-2 text-sm focus:border-sky-500 focus:outline-none"
            />
            {fieldErrors.emailId && (
              <p className="mt-1 text-xs text-rose-600">
                {fieldErrors.emailId}
              </p>
            )}
          </div>

          <div>
            <label className="mb-1 block text-xs font-semibold uppercase text-slate-500">
              Phone *
            </label>
            <input
              type="number"
              required
              value={form.phone}
              onChange={(e) => setForm({ ...form, phone: e.target.value })}
              className="w-full rounded-xl border border-slate-200 px-3.5 py-2 text-sm focus:border-sky-500 focus:outline-none"
            />
            {fieldErrors.phone && (
              <p className="mt-1 text-xs text-rose-600">{fieldErrors.phone}</p>
            )}
          </div>

          <div>
            <label className="mb-1 block text-xs font-semibold uppercase text-slate-500">
              New Password (optional)
            </label>
            <input
              type="password"
              value={form.password}
              onChange={(e) => setForm({ ...form, password: e.target.value })}
              placeholder="Leave blank to keep current"
              className="w-full rounded-xl border border-slate-200 px-3.5 py-2 text-sm focus:border-sky-500 focus:outline-none"
            />
            {fieldErrors.password && (
              <p className="mt-1 text-xs text-rose-600">
                {fieldErrors.password}
              </p>
            )}
          </div>

          <div>
            <label className="mb-1 block text-xs font-semibold uppercase text-slate-500">
              Membership Tier
            </label>
            <select
              value={form.customerCategory}
              onChange={(e) =>
                setForm({
                  ...form,
                  customerCategory: e.target.value as CustomerCategory,
                })
              }
              className="w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2 text-sm focus:border-sky-500 focus:outline-none"
            >
              <option value="SILVER">Silver</option>
              <option value="GOLD">Gold</option>
              <option value="PLATINUM">Platinum</option>
            </select>
          </div>

          <div>
            <label className="mb-1 block text-xs font-semibold uppercase text-slate-500">
              City
            </label>
            <input
              type="text"
              value={form.city}
              onChange={(e) => setForm({ ...form, city: e.target.value })}
              className="w-full rounded-xl border border-slate-200 px-3.5 py-2 text-sm focus:border-sky-500 focus:outline-none"
            />
          </div>

          <div>
            <label className="mb-1 block text-xs font-semibold uppercase text-slate-500">
              Country
            </label>
            <input
              type="text"
              value={form.country}
              onChange={(e) => setForm({ ...form, country: e.target.value })}
              className="w-full rounded-xl border border-slate-200 px-3.5 py-2 text-sm focus:border-sky-500 focus:outline-none"
            />
          </div>

          <div className="sm:col-span-2 pt-2">
            <button
              type="submit"
              disabled={saving}
              className="inline-flex items-center justify-center gap-2 rounded-xl bg-sky-600 px-5 py-2.5 text-sm font-semibold text-white hover:bg-sky-700 disabled:opacity-60 cursor-pointer"
            >
              <Save className="h-4 w-4" />
              {saving ? "Saving..." : "Save Changes"}
            </button>
          </div>
        </form>
      </div>

      <ConfirmDialog
        open={confirmSaveOpen}
        title="Save profile changes?"
        description="Your updated contact details and membership tier will take effect immediately."
        confirmLabel="Save Changes"
        loading={saving}
        onConfirm={handleConfirmSave}
        onCancel={() => setConfirmSaveOpen(false)}
      />

      <ConfirmDialog
        open={confirmDeleteOpen}
        title="Permanently delete your account?"
        description="This action cannot be undone. All your account data will be removed."
        confirmLabel="Delete Account"
        variant="danger"
        loading={deleting}
        onConfirm={handleConfirmDeleteAccount}
        onCancel={() => setConfirmDeleteOpen(false)}
      />
    </div>
  );
}
