const STATUS_MAP = {
  PENDING:            { label: '⏳ Pending',           c: '#EAB308', bg: 'rgba(234,179,8,0.1)',   b: 'rgba(234,179,8,0.25)'   },
  CONFIRMED:          { label: '✅ Confirmed',          c: '#60A5FA', bg: 'rgba(96,165,250,0.1)',  b: 'rgba(96,165,250,0.25)'  },
  PREPARING:          { label: '👨‍🍳 Preparing',        c: '#C084FC', bg: 'rgba(192,132,252,0.1)', b: 'rgba(192,132,252,0.25)' },
  READY_FOR_PICKUP:   { label: '📦 Ready',              c: '#34D399', bg: 'rgba(52,211,153,0.1)',  b: 'rgba(52,211,153,0.25)'  },
  OUT_FOR_DELIVERY:   { label: '🛵 Out for Delivery',   c: '#38BDF8', bg: 'rgba(56,189,248,0.1)',  b: 'rgba(56,189,248,0.25)'  },
  DELIVERED:          { label: '🎉 Delivered',          c: '#22C55E', bg: 'rgba(34,197,94,0.1)',   b: 'rgba(34,197,94,0.25)'   },
  CANCELLED:          { label: '❌ Cancelled',          c: '#F87171', bg: 'rgba(248,113,113,0.1)', b: 'rgba(248,113,113,0.25)' },
}

export default function OrderStatusBadge({ status }) {
  const s = STATUS_MAP[status] || { label: status, c: '#666', bg: 'rgba(102,102,102,0.1)', b: 'rgba(102,102,102,0.2)' }
  return (
    <span style={{
      display: 'inline-flex', alignItems: 'center',
      padding: '4px 12px', borderRadius: '999px',
      fontSize: '12px', fontWeight: 800, letterSpacing: '0.02em',
      color: s.c, background: s.bg, border: `1px solid ${s.b}`,
      whiteSpace: 'nowrap'
    }}>
      {s.label}
    </span>
  )
}
