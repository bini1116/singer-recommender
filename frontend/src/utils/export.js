const normalizeCell = (value) => {
  if (value === null || value === undefined) {
    return ''
  }

  const text = Array.isArray(value) ? value.join(' | ') : String(value)
  const sanitized = text.replace(/\r?\n/g, ' ')
  if (/[",]/.test(sanitized)) {
    return `"${sanitized.replace(/"/g, '""')}"`
  }
  return sanitized
}

export function downloadCsv(filename, columns, rows) {
  const header = columns.map((column) => normalizeCell(column.label)).join(',')
  const body = rows
    .map((row) =>
      columns
        .map((column) => {
          const rawValue = typeof column.value === 'function' ? column.value(row) : row[column.value]
          return normalizeCell(rawValue)
        })
        .join(',')
    )
    .join('\n')

  const blob = new Blob([`\uFEFF${[header, body].filter(Boolean).join('\n')}`], {
    type: 'text/csv;charset=utf-8;'
  })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  link.click()
  URL.revokeObjectURL(url)
}
