"use client";

interface LoadingSpinnerProps {
  size?: "sm" | "md" | "lg";
  color?: "green" | "blue" | "gray";
  text?: string;
}

export default function LoadingSpinner({
  size = "md",
  color = "green",
  text,
}: LoadingSpinnerProps) {
  const sizeClasses = {
    sm: "h-6 w-6",
    md: "h-8 w-8",
    lg: "h-12 w-12",
  };

  const colorClasses = {
    green: "border-green-600",
    blue: "border-blue-600",
    gray: "border-gray-600",
  };

  return (
    <div className="text-center">
      <div
        className={`animate-spin rounded-full border-b-2 ${sizeClasses[size]} ${colorClasses[color]} mx-auto`}></div>
      {text && <p className="mt-2 text-gray-600">{text}</p>}
    </div>
  );
}
