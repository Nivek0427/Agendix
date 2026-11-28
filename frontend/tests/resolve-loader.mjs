export async function resolve(specifier, context, nextResolve) {
  try {
    return await nextResolve(specifier, context)
  } catch (error) {
    if (specifier.startsWith('.') && !specifier.endsWith('.js') && !specifier.endsWith('.jsx')) {
      return nextResolve(`${specifier}.js`, context)
    }
    throw error
  }
}
