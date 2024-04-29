export interface EuiDropdownItem {
  id?: string;
  label?: string;
  icon?: string;
  children?: EuiDropdownItem[];
  disabled?: boolean;
  url?: string;
  urlExternal?: string;
  urlExternalTarget?: string;
  command?: () => void;
  iconLabel?: string;
}
