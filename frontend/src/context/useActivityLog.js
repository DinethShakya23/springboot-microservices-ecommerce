import { useContext } from "react";
import { ActivityLogContext } from "./ActivityLogContext";

export function useActivityLog() {
  return useContext(ActivityLogContext);
}
