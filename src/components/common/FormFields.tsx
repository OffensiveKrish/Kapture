import React from "react";

interface FieldProps {
  label: string;
  required?: boolean;
  hint?: string;
  children: React.ReactNode;
}

export const FormField: React.FC<FieldProps> = ({ label, required, hint, children }) => (
  <div className="space-y-1.5">
    <label className="block text-xs font-bold text-slate-700 uppercase tracking-wider">
      {label}
      {required && <span className="text-rose-500 ml-1">*</span>}
    </label>
    {children}
    {hint && <p className="text-xs text-slate-500">{hint}</p>}
  </div>
);

interface InputProps extends React.InputHTMLAttributes<HTMLInputElement> {}

export const FormInput: React.FC<InputProps> = (props) => (
  <input
    {...props}
    className={`w-full px-3 py-2.5 rounded-xl border border-slate-300 bg-white text-slate-900 text-sm focus:outline-none focus:border-emerald-500 focus:ring-1 focus:ring-emerald-400 placeholder-slate-400 transition-all ${props.className ?? ""}`}
  />
);

interface SelectProps extends React.SelectHTMLAttributes<HTMLSelectElement> {
  options: { value: string; label: string }[];
}

export const FormSelect: React.FC<SelectProps> = ({ options, ...props }) => (
  <select
    {...props}
    className={`w-full px-3 py-2.5 rounded-xl border border-slate-300 bg-white text-slate-900 text-sm focus:outline-none focus:border-emerald-500 focus:ring-1 focus:ring-emerald-400 transition-all ${props.className ?? ""}`}
  >
    {options.map((o) => (
      <option key={o.value} value={o.value}>
        {o.label}
      </option>
    ))}
  </select>
);

interface TextareaProps extends React.TextareaHTMLAttributes<HTMLTextAreaElement> {}

export const FormTextarea: React.FC<TextareaProps> = (props) => (
  <textarea
    rows={3}
    {...props}
    className={`w-full px-3 py-2.5 rounded-xl border border-slate-300 bg-white text-slate-900 text-sm focus:outline-none focus:border-emerald-500 focus:ring-1 focus:ring-emerald-400 placeholder-slate-400 resize-none transition-all ${props.className ?? ""}`}
  />
);

interface CheckboxProps extends React.InputHTMLAttributes<HTMLInputElement> {
  label: string;
}

export const FormCheckbox: React.FC<CheckboxProps> = ({ label, ...props }) => (
  <label className="flex items-center space-x-3 cursor-pointer group">
    <input
      type="checkbox"
      {...props}
      className="w-4 h-4 rounded border-slate-300 text-emerald-600 focus:ring-emerald-400 cursor-pointer"
    />
    <span className="text-sm text-slate-700 group-hover:text-slate-900 transition-colors">{label}</span>
  </label>
);
