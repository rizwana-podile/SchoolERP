import React from "react";
import { useParams } from "react-router-dom";
import { ScholarioLayout } from "../layouts/ScholarioLayout";
import { RoleDashboard } from "../features/dashboard/RoleDashboard";
import { AdmissionsFeature, VisitorsFeature } from "../features/admissions/AdmissionsVisitorsFeature";
import { StudentsParentsFeature } from "../features/students/StudentsParentsFeature";
import { AcademicsTimetableFeature } from "../features/academics/AcademicsTimetableFeature";
import { AttendanceFeature } from "../features/attendance/AttendanceFeature";
import { ExaminationsFeature } from "../features/examinations/ExaminationsFeature";
import { FeesFinanceFeature } from "../features/fees/FeesFinanceFeature";
import { HomeworkLmsFeature } from "../features/homework/HomeworkLmsFeature";
import { LibraryFeature } from "../features/library/LibraryFeature";
import { TransportFeature } from "../features/transport/TransportFeature";
import { HostelFeature } from "../features/hostel/HostelFeature";
import { HrPayrollFeature } from "../features/hr/HrPayrollFeature";
import { InventoryFeature } from "../features/inventory/InventoryFeature";
import { EventsCommsFeature } from "../features/notifications/EventsCommsFeature";
import { ReportsGovernanceFeature } from "../features/reports/ReportsGovernanceFeature";

export function PortalPage() {
  const { module = "dashboard" } = useParams();

  const renderModule = () => {
    switch (module) {
      case "admissions": return <AdmissionsFeature />;
      case "visitors": return <VisitorsFeature />;
      case "students": return <StudentsParentsFeature />;
      case "academics": return <AcademicsTimetableFeature />;
      case "attendance": return <AttendanceFeature />;
      case "examinations": return <ExaminationsFeature />;
      case "fees": return <FeesFinanceFeature />;
      case "homework": return <HomeworkLmsFeature />;
      case "library": return <LibraryFeature />;
      case "transport": return <TransportFeature />;
      case "hostel": return <HostelFeature />;
      case "hr": return <HrPayrollFeature mode="hr" />;
      case "payroll": return <HrPayrollFeature mode="payroll" />;
      case "inventory": return <InventoryFeature />;
      case "events": return <EventsCommsFeature mode="events" />;
      case "communications": return <EventsCommsFeature mode="communications" />;
      case "certificates": return <EventsCommsFeature mode="certificates" />;
      case "schools": return <ReportsGovernanceFeature mode="schools" />;
      case "users": return <ReportsGovernanceFeature mode="users" />;
      case "audit": return <ReportsGovernanceFeature mode="audit" />;
      case "settings": return <ReportsGovernanceFeature mode="settings" />;
      case "reports": return <ReportsGovernanceFeature mode="reports" />;
      default: return <RoleDashboard />;
    }
  };

  return <ScholarioLayout>{renderModule()}</ScholarioLayout>;
}
