import React from "react";
import { Car, Key, ShieldCheck, PhoneCall, FileText } from "lucide-react";
import { useFamilyData } from "../../context/FamilyDataContext";
import { SectionHeader } from "../common/SectionHeader";
import { SectionFooter } from "../common/SectionFooter";

export const VehiclesView: React.FC = () => {
  const { data } = useFamilyData();

  return (
    <div className="space-y-8 animate-fadeIn">
      <SectionHeader
        title="11. 🚗 Vehicles"
        subtitle="Car and two-wheeler details, registration (RC) location, insurance, and 24x7 roadside assistance"
        icon={<Car className="w-7 h-7 text-sky-600" />}
      />

      <div className="grid md:grid-cols-2 gap-6">
        {data.vehicles.map((veh) => (
          <div
            key={veh.id}
            className="bg-white rounded-2xl border border-slate-200 shadow-sm p-6 sm:p-7 space-y-5 hover:border-slate-300 transition-all flex flex-col justify-between"
          >
            <div className="space-y-4">
              <div className="flex items-start justify-between border-b border-slate-100 pb-4">
                <div>
                  <h3 className="text-xl font-bold text-slate-900">{veh.vehicleModel}</h3>
                  <span className="text-sm font-mono font-bold text-sky-700 bg-sky-50 px-2 py-0.5 rounded border border-sky-200 mt-1 inline-block">
                    {veh.registrationNumber}
                  </span>
                </div>
                <span className="text-xs font-semibold px-2.5 py-1 rounded-full bg-slate-100 text-slate-700">
                  {veh.type} • {veh.loanStatus}
                </span>
              </div>

              <div className="space-y-2 text-xs sm:text-sm text-slate-700">
                <div className="p-3 bg-slate-50 rounded-xl space-y-1">
                  <span className="text-slate-400 font-bold block uppercase text-[10px]">
                    Insurance Policy
                  </span>
                  <div className="font-semibold text-slate-900">{veh.insuranceProvider}</div>
                  <div className="text-xs text-slate-600">Policy: {veh.insurancePolicyNumber} • Expiry: {veh.insuranceExpiry}</div>
                </div>

                <div className="p-3 bg-slate-50 rounded-xl space-y-1">
                  <span className="text-slate-400 font-bold block uppercase text-[10px]">
                    RC Smart Card Location
                  </span>
                  <p className="text-xs text-slate-800 font-medium">{veh.rcBookLocation}</p>
                </div>
              </div>

              <div className="space-y-1.5 text-xs text-slate-600 bg-sky-50/60 p-3.5 rounded-xl border border-sky-200/80">
                <span className="font-bold text-sky-950 flex items-center space-x-1.5">
                  <Key className="w-3.5 h-3.5 text-sky-700" />
                  <span>Spare Keys & Maintenance:</span>
                </span>
                {veh.instructions.map((inst, i) => (
                  <p key={i}>• {inst}</p>
                ))}
              </div>
            </div>

            <div className="pt-3 border-t border-slate-100 flex items-center justify-between text-xs">
              <span className="text-slate-500 font-medium">24x7 Roadside Help:</span>
              <span className="font-bold text-slate-900">{veh.emergencyRSA}</span>
            </div>
          </div>
        ))}
      </div>

      <SectionFooter
        rememberText="Spare car keys and duplicate RC smart cards are kept in the master bedroom top shelf key box. For road accidents, immediately call ICICI Lombard RSA at 1800 2666."
        nextSectionId="valuables"
        nextSectionLabel="Gold & Valuables"
      />
    </div>
  );
};
