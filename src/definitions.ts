export interface googleAdmodPlugin {
  echo(options: { value: string }): Promise<{ value: string }>;
}
